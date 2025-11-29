package capstone.dhop.site.cronjob;

import static capstone.dhop.site.constant.StatusConstant.Subscription.*;

import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.UserSubscription;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.SubscriptionRepository;
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Subscription Scheduler")
public class SubscriptionScheduler {

    private final UserSubscriptionRepository userSubscriptionRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final StatusHelperService statusHelperService;

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    public void scanExpiredSubscriptions() {
        Instant now = Instant.now();
        Status activeStatus = statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE);
        Status expiredStatus = statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_EXPIRED);

        List<UserSubscription> expiredSubs = userSubscriptionRepository.findExpiredSubscriptions(activeStatus, now);

        for (UserSubscription sub : expiredSubs) {
            sub.setStatus(expiredStatus);
            userSubscriptionRepository.save(sub);

            if (isVipPackage(sub.getSubscription().getName())) {
                User user = sub.getUser();

                boolean hasActiveBase =
                        userSubscriptionRepository.existsByUserAndCodeAndStatus(user, BASE, activeStatus);

                if (!hasActiveBase) {
                    assignBaseSubscription(user);
                }
            }
        }
    }

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    public void removeExpiredBasePush() {
        removeExpiredPush(BASE_BOOST);
    }

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    public void removeExpiredVipPush() {
        removeExpiredPush(VIP_BOOST);
    }

    private void removeExpiredPush(String subscriptionName) {
        Status activeStatus = statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE);
        Instant now = Instant.now();

        List<UserSubscription> expiredPush = userSubscriptionRepository.findBySubscriptionNameAndStatus(
                subscriptionName, activeStatus.getStatusName());

        for (UserSubscription sub : expiredPush) {
            if (sub.getToDate() != null && sub.getToDate().isBefore(now)) {
                log.info(
                        "Removing expired push subscription name: {}",
                        sub.getSubscription().getName());
                userSubscriptionRepository.delete(sub);
            }
        }
    }

    private boolean isVipPackage(String name) {
        return name.equalsIgnoreCase(CHOREOGRAPHER_VIP) || name.equalsIgnoreCase(DANCER_VIP);
    }

    private void assignBaseSubscription(User user) {
        Subscription baseSub = subscriptionRepository
                .findByName(BASE)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));

        UserSubscription newBase = UserSubscription.builder()
                .user(user)
                .subscription(baseSub)
                .fromDate(Instant.now())
                .toDate(Instant.now().plus(baseSub.getDuration(), ChronoUnit.DAYS))
                .status(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE))
                .build();

        userSubscriptionRepository.save(newBase);
    }
}
