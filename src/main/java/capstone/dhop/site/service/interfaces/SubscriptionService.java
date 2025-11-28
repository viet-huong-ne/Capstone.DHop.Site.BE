package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.request.subscription.SubscriptionPermissionRequest;
import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.BoostedPerformerResponse;
import capstone.dhop.site.dto.response.subscription.StaffUserSubscriptionResponse;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.enums.RoleEnum;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface SubscriptionService {
    SubscriptionResponse createSubscription(SubscriptionRequest request);

    List<SubscriptionResponse> getAllSubscriptions();

    Optional<Subscription> getSubscription(Long id);

    SubscriptionResponse updateSubscription(Long id, SubscriptionRequest request);

    void deleteSubscription(Long id);

    SubscriptionResponse addPermissionToExistSubscription(Long id, Set<SubscriptionPermissionRequest> requests);

    SubscriptionResponse removePermissionToExistsSubscription(Long id, String permission);

    void defaultSubscriptionPack();

    Subscription getBaseSubscription(String name);

    PageResponse<List<StaffUserSubscriptionResponse>> getVipMembershipSubscribers(
            int pageNo, int pageSize, RoleEnum role, String sortBy);

    PageResponse<List<StaffUserSubscriptionResponse>> getBoostSubscribers(
            int pageNo, int pageSize, RoleEnum role, String sortBy);

    List<BoostedPerformerResponse> getBoostHighlightPerformers(RoleEnum role, int limit);
}
