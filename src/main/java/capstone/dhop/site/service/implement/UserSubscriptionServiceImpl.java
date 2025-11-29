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
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.repository.WalletRepository;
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

    /**
     *
     * ### 1. Booking Routes
     * - Pattern: /booking/:id
     * - Roles: CHOREOGRAPHY, GROUP, DANCER, USER
     * - Choreographer → /choreographers_home?tab=bookings&bookingId=:id
     * - Dancer → /dancer/dashboard?tab=bookings&bookingId=:id
     * <p>
     * ### 2. Schedule Routes
     * - Pattern: /schedule/:id
     * <p>
     * /profile?tab=bookings
     * <p>
     * - Roles: CHOREOGRAPHY, GROUP, DANCER, USER
     * - Choreographer → /choreographers_home?tab=schedule&scheduleId=:id
     * - Dancer → /profile?tab=schedule&scheduleId=:id
     * <p>
     * ### 3. Payment Routes
     * - Pattern: /payment/:id
     * - Roles: CHOREOGRAPHY, GROUP, DANCER, USER
     * - Choreographer → /choreographers_home?tab=wallet&paymentId=:id
     * - Dancer → /wallet?paymentId=:id (Profile không có wallet tab)
     * <p>
     * ### 4. Wallet Routes
     * - Pattern: /wallet
     * - Roles: CHOREOGRAPHY, GROUP, DANCER, USER
     * - Choreographer → /choreographers_home?tab=wallet
     * - Dancer → /wallet (Profile không có wallet tab)
     * <p>
     * ### 5. Profile Routes
     * - Pattern: /profile
     * - Roles: CHOREOGRAPHY, GROUP, DANCER, USER
     * - Choreographer → /choreographers_home?tab=profile
     * - Dancer → /profile (Default tab is 'profile')
     * <p>
     * ### 6. Choreographer Approval Routes
     * - Pattern: /choreographer/approval/:id
     * - Roles: STAFF, ADMIN
     * - Staff → /staff-dashboard?tab=approval&choreographerId=:id
     * <p>
     * ### 7. Performance Routes
     * - Pattern: /performance/:id
     * - Roles: CHOREOGRAPHY, GROUP, STAFF, ADMIN
     * - Choreographer → /choreographers_home?tab=performances&performanceId=:id
     * - Staff → /staff-dashboard?tab=performances&performanceId=:id
     * <p>
     * ### 8. Feedback Routes
     * - Pattern: /feedback/:id
     * - Roles: CHOREOGRAPHY, GROUP, DANCER, USER
     * - Choreographer → /choreographers_home?tab=feedback&feedbackId=:id
     * - Dancer → /feedback/:id (Profile không có feedback tab)
     * <p>
     * ### 9. Subscription Routes
     * - Pattern: /subscription
     * - Roles: CHOREOGRAPHY, GROUP
     * - Choreographer → /choreographers_home?tab=subscription
     * <p>
     * ### 10. Chat Routes
     * - Pattern: /chat/:conversationId
     * - Roles: CHOREOGRAPHY, GROUP, DANCER, USER
     * - All → /chat?conversationId=:id
     * <p>
     * ### 11. Notifications Page
     * - Pattern: /notifications
     * - Roles: ALL
     * - Choreographer → /choreographers_home?tab=notifications
     * - Dancer → /notifications (Profile không có notifications tab)
     * - Staff → /staff-dashboard?tab=notifications
     *
     */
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
                "Trừ tiền mua gói đăng ký: " + subscription.getName(),
                statusHelperService.get(StatusEnum.TRANSACTION_PAID));

        wallet.getTransactions().add(transaction);
        walletRepository.save(wallet);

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



}
