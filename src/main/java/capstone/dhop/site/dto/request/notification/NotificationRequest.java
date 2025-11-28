package capstone.dhop.site.dto.request.notification;

import capstone.dhop.site.model.enums.NotificationEventEnum;
import capstone.dhop.site.model.enums.NotificationType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NotificationRequest {
    private String title;
    private String userUUID;
    private String message;
    private NotificationType type;
    private String link;
    private NotificationEventEnum event;
    private Long bookingId; // ID của booking liên quan (có thể null)
    private Long complainId; // ID của complain liên quan (có thể null)
}
