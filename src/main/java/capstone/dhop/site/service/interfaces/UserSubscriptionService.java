package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.User;

public interface UserSubscriptionService {

    void userSubscribe(User user, Subscription subscription);

    ResponseData userBuySubscription(String payOsStatus, Long orderCode);

    ResponseData userCancelBuySubscription(String payOsStatus, Long orderCode);

    ResponseData checkoutUrlForSubscription(Long id);
}
