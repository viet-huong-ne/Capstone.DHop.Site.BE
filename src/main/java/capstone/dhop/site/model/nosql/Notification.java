package capstone.dhop.site.model.nosql;

import capstone.dhop.site.model.enums.NotificationEventEnum;
import capstone.dhop.site.model.enums.NotificationType;
import java.time.Instant;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "notification")
public class Notification {
    @MongoId
    private String id;

    private NotificationEventEnum event; // Event để phân loại notification
    private String bookingId; // ID của booking liên quan (có thể null nếu không liên quan đến booking)
    private String complainId; // ID của complain liên quan (có thể null nếu không liên quan đến complain)
    private String userUUID;
    private String title;
    private String message;
    private NotificationType type;
    private String link;
    private boolean read;
    private Instant createdAt;
}
