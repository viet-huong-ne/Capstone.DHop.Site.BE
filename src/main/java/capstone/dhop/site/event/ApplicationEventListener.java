package capstone.dhop.site.event;

import capstone.dhop.site.dto.payload.NotificationPayload;
import capstone.dhop.site.dto.payload.NotificationType;
import capstone.dhop.site.service.interfaces.ConversationService;
import capstone.dhop.site.service.interfaces.NotificationService;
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
}
