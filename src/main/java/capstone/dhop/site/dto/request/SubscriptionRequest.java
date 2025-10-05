package capstone.dhop.site.dto.request;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "yêu cầu nhập hết tất cả các field")
public class SubscriptionRequest {
    @NotBlank
    @ErrorKey({
        @ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.CONTENT_SUBSCRIPTION_NOT_BLANK),
    })
    private String content;

    @NotNull(message = "DURATION_MIN_VALUE")
    @Min(value = 1, message = "DURATION_MIN_VALUE")
    private Integer duration;

    @NotBlank(message = "NAME_SUBSCRIPTION_IS_REQUIRED")
    private String name;

    @NotNull(message = "PRICE_VALUE")
    @DecimalMin(value = "0.0", inclusive = false, message = "PRICE_VALUE")
    private BigDecimal price;
}
