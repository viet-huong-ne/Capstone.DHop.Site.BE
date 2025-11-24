package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.payment.PaymentRequest;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.repository.WalletRepository;
import capstone.dhop.site.service.interfaces.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;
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

        Wallet wallet = user.getWallet();
        BigDecimal balance = wallet.getBalance();
        BigDecimal price = subscription.getPrice();

        if (balance.compareTo(price) < 0) {
            BigDecimal amountToPay = price.subtract(balance);
            // Tạo checkout URL cho phần còn thiếu
            return ResponseData.builder()
                    .code(402)
                    .message("Số dư không đủ, vui lòng thanh toán số tiền còn lại")
                    .result(paymentService.createCheckoutUrl(PaymentRequest.builder()
                            .amount(amountToPay.intValue())
                            .build()))
                    .build();
        }

        UserSubscription userSubscription = UserSubscription.builder()
                .user(user)
                .subscription(subscription)
                .status(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_PENDING))
                .build();

        if (user.getUserSubscriptions() == null) {
            user.setUserSubscriptions(new HashSet<>());
        }
        user.getUserSubscriptions().add(userSubscription);

        userSubscriptionRepository.save(userSubscription);

        // Trừ tiền trực tiếp
        wallet.setBalance(balance.subtract(price));

        WalletTransaction transaction = wallet.createTransaction(
                wallet,
                null,
                price,
                WalletTransactionType.PAYMENT,
                "Trừ tiền mua gói đăng ký: " + subscription.getName(),
                statusHelperService.get(StatusEnum.TRANSACTION_PAID));

        wallet.getTransactions().add(transaction);
        walletRepository.save(wallet);

        // Update trạng thái subscription thành active nếu thanh toán thành công
        userSubscription.setStatus(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE));
        userSubscription.setFromDate(Instant.now());
        userSubscription.setToDate(Instant.now().plus(subscription.getDuration(), ChronoUnit.DAYS));
        userSubscriptionRepository.save(userSubscription);

        return ResponseData.builder()
                .code(200)
                .message("Thành công, gói đăng ký đã được kích hoạt")
                .build();
    }
}
