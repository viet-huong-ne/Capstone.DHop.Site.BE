package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.payment.PaymentRequest;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Payment;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.PaymentRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.PaymentService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Payment Service")
public class PaymentServiceImpl implements PaymentService {

    @Value("${dhop.security.frontendUrl}")
    private String frontEndUrl;

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final StatusHelperService statusHelperService;
    private final PayOS payOS;

    @Override
    public ResponseData createCheckoutUrl(PaymentRequest request) {

        long orderCode =
                Instant.now().getEpochSecond() + ThreadLocalRandom.current().nextInt(1000, 9999);

        PaymentLinkItem paymentLinkItem = PaymentLinkItem.builder()
                .name("Nạp tiền vào ví")
                .quantity(1)
                .price(Long.valueOf(request.getAmount()))
                .build();

        CreatePaymentLinkRequest paymentLinkRequest = CreatePaymentLinkRequest.builder()
                .orderCode(orderCode)
                .description("Nạp tiền vào ví")
                .item(paymentLinkItem)
                .returnUrl(frontEndUrl + "/wallets/success")
                .cancelUrl(frontEndUrl + "/wallets/cancel")
                .amount(Long.valueOf(request.getAmount()))
                .build();

        CreatePaymentLinkResponse paymentLinkResponse = payOS.paymentRequests().create(paymentLinkRequest);

        Status status = statusHelperService.get(StatusEnum.PAYMENT_NOT_PAID);

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        paymentRepository.save(Payment.builder()
                .amount(request.getAmount())
                .orderCode(String.valueOf(orderCode))
                .status(status)
                .user(user)
                .build());

        return ResponseData.builder()
                .code(200)
                .result(paymentLinkResponse.getCheckoutUrl())
                .build();
    }
}
