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

    public static NotificationRequest bookingAccepted(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã được chấp nhận")
                .userUUID(userUUID)
                .message("Đơn đặt hàng #" + bookingId + " của bạn đã được chấp nhận.")
                .type(NotificationType.success)
                .link("/booking/" + bookingId)
                .event(NotificationEventEnum.BOOKING_ACCEPTED)
                .build();
    }

    public static NotificationRequest bookingCancelled(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã bị hủy")
                .userUUID(userUUID)
                .message("Đơn đặt hàng #" + bookingId + " của bạn đã bị hủy.")
                .type(NotificationType.warning)
                .link("/booking/" + bookingId)
                .event(NotificationEventEnum.BOOKING_CANCELLED)
                .build();
    }

    public static NotificationRequest bookingCompleted(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã hoàn tất")
                .userUUID(userUUID)
                .message("Đơn đặt hàng #" + bookingId + " của bạn đã hoàn tất.")
                .type(NotificationType.success)
                .link("/booking/" + bookingId)
                .event(NotificationEventEnum.BOOKING_COMPLETED)
                .build();
    }

    public static NotificationRequest newChatMessage(String userUUID, String conversationId) {
        return NotificationRequest.builder()
                .title("Bạn có tin nhắn mới")
                .userUUID(userUUID)
                .message("Bạn có tin nhắn mới")
                .type(NotificationType.info)
                .link("/conversations/" + conversationId)
                .event(NotificationEventEnum.CHAT_MESSAGE)
                .build();
    }


}
