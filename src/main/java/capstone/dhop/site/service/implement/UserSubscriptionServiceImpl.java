package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.payment.PaymentRequest;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.PaymentRepository;
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final PaymentRepository paymentRepository;

    @Value("${dhop.security.frontendUrl}")
    private String frontEndUrl;

    private final static String PAYOS_STATUS_PAID = "PAID";

    @Override
    @Transactional
    public void userSubscribe(User user, Subscription subscription) {
        UserSubscription userSubscription = UserSubscription.builder()
                .user(user)
                .subscription(subscription)
                .status(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE))
                .fromDate(Instant.now())
                .toDate(Instant.now().plus(30, ChronoUnit.DAYS))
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

        if (!PAYOS_STATUS_PAID.equalsIgnoreCase(payOsStatus)) {
            return ResponseData.builder()
                    .code(409)
                    .message("Thanh toán chưa được xử lý")
                    .build();
        }

        payment.setStatus(statusHelperService.get(StatusEnum.PAYMENT_PAID));

        List<UserSubscription> userSubscriptionList = userSubscriptionRepository
                .findByUserAndStatusName(user, StatusEnum.USER_SUBSCRIPTION_PENDING.getName());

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

        return ResponseData.builder()
                .code(200)
                .message("thành công")
                .build();
    }

    @Override
    @Transactional
    public ResponseData checkoutUrlForSubscription(Long id) {
        User user = authService.getCurrentUser();
        Subscription subscription = subscriptionService.getSubscription(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));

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

        PaymentRequest request = PaymentRequest.builder()
                .amount(subscription.getPrice().intValue())
                .returnUrl(frontEndUrl + "/subscription/success")
                .cancelUrl(frontEndUrl + "/subscription/fail")
                .build();
        return paymentService.createCheckoutUrl(request);
    }
}
