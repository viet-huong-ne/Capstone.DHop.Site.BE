package capstone.dhop.site.event;

import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.model.enums.NotificationEventEnum;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class NotificationEvent extends ApplicationEvent {
    private final String userUUID;
    private final NotificationEventEnum eventType;
    private final NotificationRequest request;

    public NotificationEvent(
            Object source, String userUUID, NotificationEventEnum eventType, NotificationRequest request) {
        super(source);
        this.userUUID = userUUID;
        this.eventType = eventType;
        this.request = request;
    }
}
