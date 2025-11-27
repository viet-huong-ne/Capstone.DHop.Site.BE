package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.request.subscription.SubscriptionPermissionRequest;
import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.SubscriptionPermissionResponse;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.dto.response.user.UserSubscriptionResponse;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.UserSubscription;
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
                .permissions(subscription.getPermissions().stream()
                        .map(p -> SubscriptionPermissionResponse.builder()
                                .key(p.getPermission())
                                .value(p.getValue())
                                .build())
                        .collect(Collectors.toSet()))
                .build();
    }

    public static Subscription build(SubscriptionRequest request) {
        return Subscription.builder()
                .content(request.getContent())
                .duration(request.getDuration())
                .name(request.getName())
                .price(request.getPrice())
                .build();
    }

    public static SubscriptionPermissionRequest buildSubscriptionPermission(String permission, Integer value) {
        return SubscriptionPermissionRequest.builder()
                .permission(permission)
                .value(value)
                .build();
    }

    public static UserSubscriptionResponse buildUserSubscription(UserSubscription us) {
        return UserSubscriptionResponse.builder()
                .id(us.getId())
                .fromDate(us.getFromDate())
                .toDate(us.getToDate())
                .statusName(us.getStatus().getStatusName())
                .name(us.getSubscription().getName())
                .content(us.getSubscription().getContent())
                .duration(us.getSubscription().getDuration())
                .permissions(us.getSubscription().getPermissions().stream()
                        .map(p -> SubscriptionPermissionResponse.builder()
                                .key(p.getPermission())
                                .value(p.getValue())
                                .build())
                        .collect(Collectors.toSet()))
                .build();
    }
}
