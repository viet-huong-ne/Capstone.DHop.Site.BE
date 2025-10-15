package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.payment.PaymentRequest;
import capstone.dhop.site.model.Payment;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.PaymentRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.PaymentService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Payment Service")
public class PaymentServiceImpl implements PaymentService {

    @Value("${dhop.security.frontendUrl}")
    private String frontEndUrl;

    private final AuthService authService;
    private final PaymentRepository paymentRepository;
    private final StatusHelperService statusHelperService;
    private final PayOS payOS;

    @Override
    public ResponseData createCheckoutUrl(PaymentRequest request) {

        CreatePaymentLinkResponse linkResponse = createPaymentLinkResponse(request);

        Status status = statusHelperService.get(StatusEnum.PAYMENT_NOT_PAID);

        User user = authService.getCurrentUser();

        paymentRepository.save(Payment.builder()
                .amount(request.getAmount())
                .orderCode(String.valueOf(linkResponse.getOrderCode()))
                .status(status)
                .user(user)
                .build());

        return ResponseData.builder()
                .code(200)
                .result(linkResponse.getCheckoutUrl())
                .build();
    }

    private CreatePaymentLinkResponse createPaymentLinkResponse(PaymentRequest request) {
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

        return payOS.paymentRequests().create(paymentLinkRequest);
    }
}
