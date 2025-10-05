package capstone.dhop.site.dto.request.subscription;

import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

import static capstone.dhop.site.exception.ErrorConstant.DURATION_MIN_VALUE;
import static capstone.dhop.site.exception.ErrorConstant.PRICE_VALUE;

@Getter
@Builder
public class UpdateSubscriptionRequest {
    private Long id;
    private String content;

    @Min(value = 1)
    @ErrorKey(@ErrorKey.Mapping(constraint = Min.class, error = DURATION_MIN_VALUE))
    private Integer duration;

    private String name;

    @DecimalMin(value = "0.0", inclusive = false)
    @ErrorKey(@ErrorKey.Mapping(constraint = DecimalMin.class, error = PRICE_VALUE))
    private BigDecimal price;

    private Long status;
}
