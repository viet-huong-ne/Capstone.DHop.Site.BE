package capstone.dhop.site.dto.request.payment;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PaymentRequest {
    private Integer amount;
    private String returnUrl;
    private String cancelUrl;
}
