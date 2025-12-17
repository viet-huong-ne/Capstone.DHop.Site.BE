package capstone.dhop.site.dto.request.fcm;

import capstone.dhop.site.model.enums.NotificationEventEnum;
import capstone.dhop.site.model.enums.NotificationType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Builder
@Setter
public class FirebaseNotificationRequest {
    private String id;
    private String userUUID;
    private String title;
    private String message;
    private NotificationType type;
    private String link;
    private boolean read;
    private Instant createdAt;
    // Category fields - để FE biết loại notification
    private String notificationType; // "BOOKING", "CHAT", "COMPLAIN", "SUBSCRIPTION", "STAFF_APPROVAL"
    private String notificationTypeDescription; // Mô tả category
    // Optional fields - chỉ có khi liên quan
    private String bookingId; // Chỉ có khi notificationType = BOOKING hoặc COMPLAIN
    private String conversationId; // Chỉ có khi notificationType = CHAT
    private String complainId; // Chỉ có khi notificationType = COMPLAIN
    private String subscriptionId; // Chỉ có khi notificationType = SUBSCRIPTION
}
