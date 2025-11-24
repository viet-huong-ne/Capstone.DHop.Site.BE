package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.dto.request.notification.notification.NotificationResponse;
import capstone.dhop.site.model.enums.NotificationEventEnum;
import capstone.dhop.site.model.enums.NotificationType;
import capstone.dhop.site.model.nosql.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public static NotificationResponse response(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .userUUID(notification.getUserUUID())
                .createdAt(notification.getCreatedAt())
                .read(notification.isRead())
                .link(notification.getLink())
                .build();
    }

    public static NotificationRequest newBooking(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Bạn có đơn đặt mới")
                .userUUID(userUUID)
                .message("Một khách hàng vừa đặt đơn số #" + bookingId)
                .type(NotificationType.info)
                .link("/booking/" + bookingId)
                .event(NotificationEventEnum.NEW_BOOKING)
                .build();
    }
}
