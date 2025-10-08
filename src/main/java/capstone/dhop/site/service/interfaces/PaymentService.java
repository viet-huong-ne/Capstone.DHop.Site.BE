package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.payment.PaymentRequest;

public interface PaymentService {

    ResponseData createCheckoutUrl(PaymentRequest request);
}
