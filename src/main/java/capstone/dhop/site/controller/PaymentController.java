package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.payment.PaymentRequest;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.service.interfaces.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payment")
@Tag(name = "Payment Controller")
class PaymentController {

    private final PaymentService paymentService;

    @Value("${dhop.site.minValueDepositMoneyToWallet}")
    private int minValueDepositMoneyToWallet;

    @Value("${dhop.security.frontendUrl}")
    private String frontEndUrl;
    
    @PostMapping("/checkout")
    @Operation(summary = "Create checkout QR for payment")
    ResponseEntity<ResponseData> checkout(@RequestBody PaymentRequest request) {
        if (request.getAmount() < minValueDepositMoneyToWallet) {
            throw new ApplicationException(ErrorConstant.PAYMENT_MIN_VALUE_ERROR);
        }
        PaymentRequest paymentRequest = PaymentRequest.builder()
                .amount(request.getAmount())
                .cancelUrl(frontEndUrl + "/wallets/fail")
                .returnUrl(frontEndUrl + "/wallets/success")
                .build();
        return ResponseEntity.ok(paymentService.createCheckoutUrl(paymentRequest));
    }
}
