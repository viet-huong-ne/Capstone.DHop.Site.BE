package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.User;

public interface UserSubscriptionService {

    void userSubscribe(User user, Subscription subscription);
}
