package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.payment.PaymentRequest;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.PaymentRepository;
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.repository.WalletRepository;
import capstone.dhop.site.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    private final PaymentRepository paymentRepository;

    private static final String PAID_PAYOS_STATUS = "PAID";
    private static final String CANCELLED_PAYOS_STATUS = "CANCELLED";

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
    public ResponseData userBuySubscription(String payOsStatus, Long orderCode) {
        Payment payment = paymentRepository
                .findByOrderCode(String.valueOf(orderCode))
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PAYMENT_NOT_FOUND));

        if (payment.getStatus().getStatusName().equals(StatusEnum.PAYMENT_PAID.getName())) {
            return ResponseData.builder()
                    .code(400)
                    .message("Thanh toán đã được xử lý")
                    .build();
        }

        User user = payment.getUser();
        if (user == null) {
            throw new ApplicationException(ErrorConstant.PAYMENT_NOT_LINK_TO_AN_USER);
        }

        if (!PAID_PAYOS_STATUS.equalsIgnoreCase(payOsStatus)) {
            return ResponseData.builder()
                    .code(409)
                    .message("Thanh toán chưa được xử lý")
                    .build();
        }

        payment.setStatus(statusHelperService.get(StatusEnum.PAYMENT_PAID));

        Wallet wallet = payment.getUser().getWallet();

        WalletTransaction transaction = wallet.createTransaction(
                wallet,
                payment,
                BigDecimal.valueOf(payment.getAmount()),
                WalletTransactionType.PAYMENT,
                "Thanh toán subscription qua PayOS, orderCode: " + payment.getOrderCode(),
                statusHelperService.get(StatusEnum.TRANSACTION_PAID)
        );

        wallet.getTransactions().add(transaction);

        walletRepository.save(wallet);
        paymentRepository.save(payment);

        List<UserSubscription> userSubscriptionList = userSubscriptionRepository.findByUserAndStatusName(
                user, StatusEnum.USER_SUBSCRIPTION_PENDING.getName());

        if (userSubscriptionList.isEmpty()) {
            return ResponseData.builder()
                    .code(404)
                    .message("Không tìm thấy subscription đang chờ xử lý")
                    .build();
        }

        Status newStatus = statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE);
        Instant now = Instant.now();

        userSubscriptionList.forEach(us -> {
            us.setStatus(newStatus);
            us.setFromDate(now);
            us.setToDate(now.plus(us.getSubscription().getDuration(), ChronoUnit.DAYS));
        });

        userSubscriptionRepository.saveAll(userSubscriptionList);
        paymentRepository.save(payment);

        return ResponseData.builder().code(200).message("thành công").build();
    }

    @Override
    public ResponseData userCancelBuySubscription(String payOsStatus, Long orderCode) {
        User user = authService.getCurrentUser();
        Payment payment = paymentRepository
                .findByOrderCode(String.valueOf(orderCode))
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PAYMENT_NOT_FOUND));
        payment.setStatus(statusHelperService.get(StatusEnum.PAYMENT_NOT_PAID));
        payment.setUser(user);
        paymentRepository.save(payment);
        return ResponseData.builder()
                .message("Subscription canceled successfully")
                .result(null)
                .build();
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
                    .message("Not enough balance, please pay the remaining amount")
                    .result(paymentService.createCheckoutUrl(PaymentRequest.builder().amount(amountToPay.intValue()).build()))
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
                "Trừ tiền mua subscription: " + subscription.getName(),
                statusHelperService.get(StatusEnum.TRANSACTION_PAID)
        );

        wallet.getTransactions().add(transaction);
        walletRepository.save(wallet);

        // Update trạng thái subscription thành active nếu thanh toán thành công
        userSubscription.setStatus(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE));
        userSubscription.setFromDate(Instant.now());
        userSubscription.setToDate(Instant.now().plus(subscription.getDuration(), ChronoUnit.DAYS));
        userSubscriptionRepository.save(userSubscription);

        return ResponseData.builder()
                .message("Success, subscription activated")
                .build();
    }

}
