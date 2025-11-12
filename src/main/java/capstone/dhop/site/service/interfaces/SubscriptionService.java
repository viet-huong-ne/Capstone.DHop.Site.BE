package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.payment.PaymentRequest;
import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Subscription;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface SubscriptionService {
    SubscriptionResponse createSubscription(SubscriptionRequest request);

    List<SubscriptionResponse> getAllSubscriptions();

    Optional<Subscription> getSubscription(Long id);

    SubscriptionResponse updateSubscription(Long id, SubscriptionRequest request);

    void deleteSubscription(Long id);

    SubscriptionResponse addPermissionToExistSubscription(Long id, Set<String> permissions);

    SubscriptionResponse removePermissionToExistsSubscription(Long id, String permission);

    void defaultSubscriptionPack();

    Subscription getBaseSubscription(String name);
}
