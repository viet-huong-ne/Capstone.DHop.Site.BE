package capstone.dhop.site.dto.response.subscription;

import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.SubscriptionPermission;
import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SubscriptionResponse {
    private Long id;
    private String content;
    private Integer duration;
    private String name;
    private BigDecimal price;
    private String statusName;
    private Set<String> subscriptionPermission;

    public static SubscriptionResponse toDto(Subscription subscription) {
        return SubscriptionResponse.builder()
                .id(subscription.getId())
                .duration(subscription.getDuration())
                .content(subscription.getContent())
                .name(subscription.getName())
                .price(subscription.getPrice())
                .statusName(subscription.getStatus().getStatusName())
                .subscriptionPermission(subscription.getPermissions().stream()
                        .map(SubscriptionPermission::getPermission)
                        .collect(Collectors.toSet()))
                .build();
    }
}
