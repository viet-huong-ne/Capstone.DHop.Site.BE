package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.model.Subscription;

import java.util.List;
import java.util.Set;

public interface SubscriptionService {
    SubscriptionResponse createSubscription(SubscriptionRequest request);

    List<SubscriptionResponse> getAllSubscriptions();

    SubscriptionResponse getSubscription(Long id);

    SubscriptionResponse updateSubscription(Long id, SubscriptionRequest request);

    void deleteSubscription(Long id);

    SubscriptionResponse addPermissionToExistSubscription(Long id, Set<String> permissions);

    SubscriptionResponse removePermissionToExistsSubscription(Long id, String permission);

    void defaultSubscriptionPack();

    Subscription getSubscriptionByName(String name);
}
