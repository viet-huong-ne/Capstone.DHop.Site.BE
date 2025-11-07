package capstone.dhop.site.dto.response.subscription;

import java.math.BigDecimal;

import capstone.dhop.site.model.Subscription;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
public class SubscriptionResponse {
    private Long id;
    private String content;
    private Integer duration;
    private String name;
    private BigDecimal price;
    private String statusName;

    public static SubscriptionResponse toDto(Subscription subscription) {
        return SubscriptionResponse.builder()
                .id(subscription.getId())
                .duration(subscription.getDuration())
                .content(subscription.getContent())
                .name(subscription.getName())
                .price(subscription.getPrice())
                .statusName(subscription.getStatus().getStatusName())
                .build();
    }
}
