package capstone.dhop.site.service.implement;

import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.UserSubscription;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.UserSubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "User Subscription Service")
@Transactional(rollbackFor = ApplicationException.class)
class UserSubscriptionServiceImpl implements UserSubscriptionService {

    private final StatusHelperService statusHelperService;
    private final UserSubscriptionRepository userSubscriptionRepository;

    @Override
    public void userSubscribe(User user, Subscription subscription) {
        UserSubscription userSubscription = UserSubscription.builder()
                .user(user)
                .subscription(subscription)
                .status(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE))
                .fromDate(Instant.now())
                .toDate(Instant.now().plus(30, ChronoUnit.DAYS))
                .build();
        user.setUserSubscriptions(Set.of(userSubscription));
        userSubscriptionRepository.save(userSubscription);
    }
}
