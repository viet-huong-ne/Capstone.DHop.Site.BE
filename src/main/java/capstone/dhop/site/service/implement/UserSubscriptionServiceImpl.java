package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.payment.PaymentRequest;
import capstone.dhop.site.dto.response.user.UserSubscriptionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.SubscriptionMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.PlatformWalletRepository;
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.repository.WalletRepository;
import capstone.dhop.site.repository.WalletTransactionRepository;
import capstone.dhop.site.service.interfaces.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "User Subscription Service")
@Transactional(rollbackFor = ApplicationException.class)
class UserSubscriptionServiceImpl implements UserSubscriptionService {

    private final StatusHelperService statusHelperService;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final SubscriptionService subscriptionService;
    private final AuthService authService;
    private final PaymentService paymentService;
    private final WalletRepository walletRepository;
    private final PlatformWalletRepository platformWalletRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    @Override
    @Transactional
    public void userSubscribe(User user, Subscription subscription) {
        UserSubscription userSubscription = UserSubscription.builder()
                .user(user)
                .subscription(subscription)
                .status(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE))
                .fromDate(Instant.now())
                .toDate(Instant.now().plus(subscription.getDuration(), ChronoUnit.DAYS))
                .build();
        user.setUserSubscriptions(Set.of(userSubscription));
        userSubscriptionRepository.save(userSubscription);
    }

    @Override
    @Transactional
    public ResponseData checkoutUrlForSubscription(Long id) {
        User user = authService.getCurrentUser();
        Subscription subscription = subscriptionService
                .getSubscription(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));

        // Chỉ cho phép mua gói đang active
        if (subscription.getStatus() == null
                || !StatusEnum.SUBSCRIPTION_ACTIVE
                        .getName()
                        .equals(subscription.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND);
        }

        Wallet wallet = user.getWallet();
        BigDecimal balance = wallet.getBalance();
        BigDecimal price = subscription.getPrice();

        if (balance.compareTo(price) < 0) {
            BigDecimal amountToPay = price.subtract(balance);
            return ResponseData.builder()
                    .code(402)
                    .message("Số dư không đủ, vui lòng thanh toán số tiền còn lại")
                    .result(paymentService.createCheckoutUrl(PaymentRequest.builder()
                            .amount(amountToPay.intValue())
                            .build()))
                    .build();
        }

        handleExistingSubscriptions(user, subscription);

        wallet.setBalance(balance.subtract(price));

        WalletTransaction transaction = wallet.createTransaction(
                wallet,
                null,
                price,
                WalletTransactionType.PAYMENT,
                "Trừ tiền mua gói đăng ký: " + subscription.getContent(),
                statusHelperService.get(StatusEnum.TRANSACTION_PAID));

        wallet.getTransactions().add(transaction);
        walletRepository.save(wallet);

        // Chuyển tiền subscription vào platform wallet
        PlatformWallet platformWallet = platformWalletRepository
                .findPlatformWallet()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PLATFORM_WALLET_NOT_FOUND));

        BigDecimal currentPlatformBalance =
                platformWallet.getBalance() != null ? platformWallet.getBalance() : BigDecimal.ZERO;
        platformWallet.setBalance(currentPlatformBalance.add(price));
        platformWalletRepository.save(platformWallet);

        // Tạo WalletTransaction PLATFORM_FEE cho platform wallet
        WalletTransaction platformTransaction = WalletTransaction.builder()
                .platformWallet(platformWallet)
                .type(WalletTransactionType.PLATFORM_FEE)
                .amount(price)
                .description("Thanh toán gói subscription: " + subscription.getName())
                .status(statusHelperService.get(StatusEnum.TRANSACTION_PAID))
                .build();

        walletTransactionRepository.save(platformTransaction);

        log.info(
                "Subscription payment {} transferred to platform wallet for subscription: {}",
                price,
                subscription.getName());

        // 4. Tạo và Active gói mới NGAY LẬP TỨC (Bỏ qua bước Pending)
        UserSubscription userSubscription = UserSubscription.builder()
                .user(user)
                .subscription(subscription)
                .fromDate(Instant.now())
                .toDate(Instant.now().plus(subscription.getDuration(), ChronoUnit.DAYS))
                .status(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE))
                .build();

        if (user.getUserSubscriptions() == null) {
            user.setUserSubscriptions(new HashSet<>());
        }
        user.getUserSubscriptions().add(userSubscription);

        userSubscriptionRepository.save(userSubscription);

        return ResponseData.builder()
                .code(200)
                .message("Thành công, gói đăng ký đã được kích hoạt")
                .build();
    }

    private void handleExistingSubscriptions(User user, Subscription newSubscription) {
        // Lấy danh sách các gói đang ACTIVE
        List<UserSubscription> activeSubs =
                userSubscriptionRepository.findByUserAndStatusName(user, StatusEnum.USER_SUBSCRIPTION_ACTIVE.getName());

        String newCode = newSubscription.getName();

        for (UserSubscription currentSub : activeSubs) {
            String currentCode = currentSub.getSubscription().getName();

            // LOGIC 1: Xử lý nhóm gói CHÍNH (Base/VIP)
            // Nếu gói mới là VIP => Cần hủy gói BASE hiện tại HOẶC gói VIP cũ (nếu muốn đổi gói VIP)
            if (isVipPackage(newCode)) {
                if (isBasePackage(currentCode) || isVipPackage(currentCode)) {
                    // Hủy gói cũ (Base hoặc VIP cũ đều hủy)
                    cancelSubscription(currentSub);
                }
            }

            // LOGIC 2: Xử lý nhóm gói BOOST
            // Mua Boost mới -> Hủy Boost cũ (ghi đè)
            if (isBoostPackage(newCode) && isBoostPackage(currentCode)) {
                cancelSubscription(currentSub);
            }
        }
    }

    private void cancelSubscription(UserSubscription sub) {
        sub.setStatus(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_INACTIVE));
        sub.setToDate(Instant.now());
        userSubscriptionRepository.save(sub);
    }

    private boolean isBasePackage(String name) {
        return StatusConstant.Subscription.BASE.equals(name);
    }

    private boolean isVipPackage(String name) {
        return name.equalsIgnoreCase("SUBSCRIPTION_VIP_CHOREOGRAPHER")
                || name.equalsIgnoreCase("SUBSCRIPTION_VIP_DANCER");
    }

    private boolean isBoostPackage(String name) {
        return name.contains("BOOST");
    }

    @Override
    public Set<UserSubscriptionResponse> getCurrentUserSubscription() {
        User user = authService.getCurrentUser();
        Set<UserSubscription> userSubscriptions = userSubscriptionRepository.getByUserId(user.getId());
        return userSubscriptions.stream()
                .map(SubscriptionMapper::buildUserSubscription)
                .collect(Collectors.toSet());
    }

    @Override
    public void requirePermission(String permission) {
        User user = authService.getCurrentUser();
        Set<String> permissions = user.getCurrentUserSubscriptionsPermissions();

        if (!permissions.contains(permission)) {
            throw new ApplicationException(ErrorConstant.PERMISSION_DENIED);
        }
    }
}
