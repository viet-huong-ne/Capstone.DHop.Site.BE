package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.SubscriptionPermission;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class SubscriptionMapper {
    public static SubscriptionResponse build(Subscription subscription) {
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
