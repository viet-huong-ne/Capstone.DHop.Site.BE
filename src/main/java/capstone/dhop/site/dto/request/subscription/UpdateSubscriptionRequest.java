package capstone.dhop.site.dto.request.subscription;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UpdateSubscriptionRequest {
    private Long id;
    private String content;

    @Min(value = 1, message = "Duration must be at least 1")
    private Integer duration;

    private String name;

    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    private Long status;
}
