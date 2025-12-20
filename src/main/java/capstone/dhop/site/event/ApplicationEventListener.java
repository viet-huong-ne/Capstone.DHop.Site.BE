package capstone.dhop.site.event;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.nosql.Notification;
import capstone.dhop.site.service.interfaces.*;
import com.corundumstudio.socketio.SocketIOServer;
import java.util.LinkedList;
import java.util.Queue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "Application Event Listener")
class ApplicationEventListener {

    private final ConversationService conversationService;
    private final SubscriptionService subscriptionService;
    private final UserSubscriptionService userSubscriptionService;
    private final MetaDataService metaDataService;
    private final SocketIOServer server;
    private final NotificationService notificationService;
    private final FcmService fcmService;
    private final UserService userService;

    @Async
    @EventListener
    void notificationEventListener(NotificationEvent event) {
        try {
            if (event.getUserUUID() == null || event.getUserUUID().isBlank()) {
                throw new IllegalArgumentException("userUUID cannot be empty");
            }

            Queue<NotificationEvent> notificationQueue = new LinkedList<>();
            notificationQueue.offer(event);

            while (!notificationQueue.isEmpty()) {
                NotificationEvent queuedEvent = notificationQueue.poll();
                server.getRoomOperations(queuedEvent.getUserUUID())
                        .sendEvent(queuedEvent.getEventType().toString(), queuedEvent.getRequest());
                log.info("Notification sent to user: {}", queuedEvent.getUserUUID());
            }

        } catch (Exception e) {
            log.error("Failed to send event notification: {}", e.getMessage());
        }
    }

    @Async
    @EventListener
    void onNotificationReceived(NotificationEvent event) {
        try {
            // Save notification to database
            Notification noti = notificationService.saveNotification(event.getRequest());
            log.info("Notification created: {}", event.getRequest());
            User user = userService.getUserByUUID(event.getUserUUID());
            // Send push notification via FCM
            if (event.getUserUUID() != null && !event.getUserUUID().isBlank() && user.getToken() != null) {
                try {
                    fcmService.sendNotificationToUser(event.getUserUUID(), noti);
                    log.info("FCM push notification sent to user: {}", event.getUserUUID());
                } catch (Exception e) {
                    log.error("Failed to send FCM push notification to user: {}", event.getUserUUID(), e);
                }
            }
        } catch (Exception e) {
            log.error("Failed to create notification: {}", e.getMessage());
        }
    }

    @Async
    @EventListener
    void profileUpdateEventListener(UserProfileUpdateEvent event) {
        try {
            conversationService.updateParticipantsInfo(event.getUserUUID(), event.getNewAvatar(), event.getNewName());
        } catch (Exception e) {
            log.error("Failed to update participants info: {}", e.getMessage());
        }
    }

    @Async
    @EventListener
    void userSubscriptionEventListener(UserRegisterEvent event) {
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
    void userMetaDataEventListener(MetaDataEvent event) {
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
