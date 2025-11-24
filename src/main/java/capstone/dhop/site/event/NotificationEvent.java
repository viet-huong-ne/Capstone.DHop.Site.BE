package capstone.dhop.site.event;

import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.model.enums.NotificationEventEnum;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class NotificationEvent extends ApplicationEvent {
    private final String userUUID;
    private final NotificationEventEnum NotificationEventEnum;
    private final NotificationRequest notificationRequest;

    public NotificationEvent(Object source, String userUUID, NotificationEventEnum NotificationEventEnum, NotificationRequest notificationRequest) {
        super(source);
        this.userUUID = userUUID;
        this.NotificationEventEnum = NotificationEventEnum;
        this.notificationRequest = notificationRequest;
    }
}
