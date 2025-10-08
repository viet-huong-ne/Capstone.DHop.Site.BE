package capstone.dhop.site.dto.request.payment;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.Min;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PaymentRequest {

    @Min(value = 50000)
    @ErrorKey(@ErrorKey.Mapping(constraint = Min.class, error = ErrorConstant.PAYMENT_MIN_VALUE_ERROR))
    private Integer amount;
}
