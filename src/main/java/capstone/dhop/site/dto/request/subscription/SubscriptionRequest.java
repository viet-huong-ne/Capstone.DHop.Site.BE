package capstone.dhop.site.dto.request.subscription;

import capstone.dhop.site.exception.ErrorKey;
import capstone.dhop.site.model.Subscription;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Set;

import static capstone.dhop.site.exception.ErrorConstant.*;

@Getter
@Builder
@Schema(description = "yêu cầu nhập hết tất cả các field")
public class SubscriptionRequest {
    @NotBlank
    @ErrorKey({
            @ErrorKey.Mapping(constraint = NotBlank.class, error = CONTENT_SUBSCRIPTION_NOT_BLANK),
    })
    private String content;

    @NotNull
    @Min(value = 1)
    @ErrorKey({
            @ErrorKey.Mapping(constraint = NotNull.class, error = DURATION_MIN_VALUE),
            @ErrorKey.Mapping(constraint = Min.class, error = DURATION_MIN_VALUE)
    })
    private Integer duration;

    @NotBlank
    @ErrorKey(@ErrorKey.Mapping(constraint = NotBlank.class, error = NAME_SUBSCRIPTION_IS_REQUIRED))
    private String name;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @ErrorKey({
            @ErrorKey.Mapping(constraint = NotNull.class, error = PRICE_VALUE),
            @ErrorKey.Mapping(constraint = DecimalMin.class, error = PRICE_VALUE)
    })
    private BigDecimal price;

    private Set<String> subscriptionPermission;

    public static Subscription toEntity(SubscriptionRequest request) {
        return Subscription.builder()
                .content(request.getContent())
                .duration(request.getDuration())
                .name(request.getName())
                .price(request.getPrice())
                .build();
    }
}
