package capstone.dhop.site.event;

import capstone.dhop.site.dto.payload.NotificationPayload;
import capstone.dhop.site.dto.payload.NotificationType;
import capstone.dhop.site.service.interfaces.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoginEventListener {

    private final NotificationService notificationService;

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
}
