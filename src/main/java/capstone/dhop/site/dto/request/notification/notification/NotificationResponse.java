package capstone.dhop.site.dto.request.notification.notification;

import capstone.dhop.site.model.enums.NotificationType;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class NotificationResponse {
    private String id;
    private String userUUID;
    private String title;
    private String message;
    private NotificationType type;
    private String link;
    private boolean read;
    private Instant createdAt;
}
