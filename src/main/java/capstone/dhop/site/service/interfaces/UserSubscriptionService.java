package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.response.user.UserSubscriptionResponse;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.User;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;
import java.util.Set;

public interface UserSubscriptionService {

    void userSubscribe(User user, Subscription subscription);

    ResponseData checkoutUrlForSubscription(Long id);

    Set<UserSubscriptionResponse> getCurrentUserSubscription();
}
