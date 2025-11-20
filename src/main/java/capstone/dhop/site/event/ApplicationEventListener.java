package capstone.dhop.site.event;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.dto.payload.NotificationPayload;
import capstone.dhop.site.dto.payload.NotificationType;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.User;
import capstone.dhop.site.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "Application Event Listener")
class ApplicationEventListener {

    private final NotificationService notificationService;
    private final ConversationService conversationService;
    private final SubscriptionService subscriptionService;
    private final UserSubscriptionService userSubscriptionService;
    private final MetaDataService metaDataService;

    @Async
    @EventListener
    public void handleLoginEvent(UserLoginEvent event) {
        try {
            NotificationPayload payload = NotificationPayload.builder()
                    .message(event.getMessage())
                    .type(NotificationType.info)
                    .build();

            notificationService.sendNotificationToUser(event.getUserUUID(), payload);
        } catch (Exception e) {
            log.error("Failed to send login notification: {}", e.getMessage());
        }
    }

    @Async
    @EventListener
    void handleProfileUpdateEvent(UserProfileUpdateEvent event) {
        try {
            conversationService.updateParticipantsInfo(event.getUserUUID(), event.getNewAvatar(), event.getNewName());
        } catch (Exception e) {
            log.error("Failed to update participants info: {}", e.getMessage());
        }
    }

    @Async
    @EventListener
    void handleChoreographerOrDancerRegisterEvent(UserRegisterEvent event) {
        try {
            User user = event.getUser();

            if (!user.getUserSubscriptions().isEmpty()) {
                return;
            }

            Subscription subscription = subscriptionService.getBaseSubscription(StatusConstant.Subscription.BASE);

            if (subscription != null) {
                userSubscriptionService.userSubscribe(user, subscription);
            }
        } catch (Exception e) {
            log.error("Failed to send register notification: {}", e.getMessage());
        }
    }

    @Async
    @EventListener
    void metaDataEventListener(MetaDataEvent event) {
        try {
            if (event.getDancer() != null && event.getChoreography() == null) {
                metaDataService.syncDancerToMetaData(event.getDancer());
            } else if (event.getDancer() == null && event.getChoreography() != null) {
                metaDataService.syncChoreographerToMetaData(event.getChoreography());
            }
        } catch (Exception e) {
            log.error("Failed to sync data: {}", e.getMessage());
        }
    }
}
