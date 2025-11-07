package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;

import java.util.List;

public interface SubscriptionService {
    SubscriptionResponse createSubscription(SubscriptionRequest request);

    List<SubscriptionResponse> getAllSubscriptions();

    SubscriptionResponse getSubscription(Long id);

    SubscriptionResponse updateSubscription(Long id, SubscriptionRequest request);

    void deleteSubscription(Long id);
}
