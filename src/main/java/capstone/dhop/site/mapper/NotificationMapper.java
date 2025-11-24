package capstone.dhop.site.mapper;

import static capstone.dhop.site.model.enums.NotificationType.info;

import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.dto.request.notification.notification.NotificationResponse;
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

    public static NotificationRequest newBooking(Long bookingId) {
        return NotificationRequest.builder()
                .type(info)
                .title("Bạn có đơn đặt hàng mới")
                .message("Bạn có đơn đặt hàng mới")
                .data(bookingId)
                .build();
    }
}
