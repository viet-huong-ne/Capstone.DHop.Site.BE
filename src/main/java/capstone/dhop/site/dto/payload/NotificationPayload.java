package capstone.dhop.site.dto.payload;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NotificationPayload {
    private String title;
    private String message;
    private NotificationType type;
    private Object data;
}
