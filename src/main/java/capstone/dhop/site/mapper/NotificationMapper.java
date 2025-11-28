package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.dto.request.notification.notification.NotificationResponse;
import capstone.dhop.site.dto.request.staff.ApprovalAction;
import capstone.dhop.site.model.enums.NotificationCategory;
import capstone.dhop.site.model.enums.NotificationEventEnum;
import capstone.dhop.site.model.enums.NotificationType;
import capstone.dhop.site.model.nosql.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public static NotificationResponse response(Notification notification) {
        NotificationCategory category = NotificationCategory.fromEvent(notification.getEvent());

        NotificationResponse.NotificationResponseBuilder builder = NotificationResponse.builder()
                .id(notification.getId())
                .userUUID(notification.getUserUUID())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .link(notification.getLink())
                .read(notification.isRead())
                .createdAt(notification.getCreatedAt())
                .notificationType(category != null ? category.getCode() : null)
                .notificationTypeDescription(category != null ? category.getDescription() : null);

        // Chỉ set field liên quan đến category
        if (category == NotificationCategory.BOOKING || category == NotificationCategory.COMPLAIN) {
            builder.bookingId(notification.getBookingId());
        }

        if (category == NotificationCategory.CHAT) {
            // Extract conversationId từ link: "/conversations/{id}"
            String link = notification.getLink();
            if (link != null && link.contains("/conversations/")) {
                String conversationId = link.substring(link.lastIndexOf("/conversations/") + 15);
                builder.conversationId(conversationId);
            }
        }

        if (category == NotificationCategory.COMPLAIN) {
            // Extract complainId từ link hoặc có thể thêm field riêng
            String link = notification.getLink();
            if (link != null && link.contains("/complain/")) {
                String complainId = link.substring(link.lastIndexOf("/complain/") + 10);
                builder.complainId(complainId);
            } else if (notification.getBookingId() != null) {
                // Nếu không có link, có thể dùng bookingId làm complainId tạm thời
                // Hoặc có thể thêm field complainId riêng vào Notification entity sau
                builder.complainId(notification.getBookingId());
            }
        }

        if (category == NotificationCategory.SUBSCRIPTION) {
            // Extract subscriptionId từ link
            String link = notification.getLink();
            if (link != null && link.contains("/subscription/")) {
                String subscriptionId = link.substring(link.lastIndexOf("/subscription/") + 14);
                builder.subscriptionId(subscriptionId);
            }
        }

        // Không set các field không liên quan (sẽ là null và không xuất hiện trong JSON response)
        return builder.build();
    }

    public static NotificationRequest customerCreateNewBookingForChoreographer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Bạn có đơn đặt mới")
                .userUUID(userUUID)
                .message("Một khách hàng vừa đặt đơn số " + bookingId)
                .type(NotificationType.info)
                .link("/choreographers_home?tab=bookings")
                .event(NotificationEventEnum.NEW_BOOKING)
                .bookingId(bookingId)
                .build();
    }

    public static NotificationRequest reviewsNotificationForChoreographer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Bạn có đơn đặt mới")
                .userUUID(userUUID)
                .message("Một khách hàng vừa đặt đơn số " + bookingId)
                .type(NotificationType.info)
                .link("/choreographers_home?tab=reviews")
                .event(NotificationEventEnum.NEW_BOOKING)
                .bookingId(bookingId)
                .build();
    }

    public static NotificationRequest subscriptionNotificationForChoreographer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Bạn có đơn đặt mới")
                .userUUID(userUUID)
                .message("Một khách hàng vừa đặt đơn số " + bookingId)
                .type(NotificationType.info)
                .link("/choreographers_home?tab=subscription")
                .event(NotificationEventEnum.NEW_BOOKING)
                .bookingId(bookingId)
                .build();
    }

    // Bien dao chap nhan
    public static NotificationRequest choreographerAcceptedBookingOfCustomer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã được chấp nhận")
                .userUUID(userUUID)
                .message("Đơn đặt hàng mã số" + bookingId + " của bạn đã được chấp nhận.")
                .type(NotificationType.success)
                .link("/profile?tab=bookings")
                .event(NotificationEventEnum.BOOKING_ACCEPTED)
                .bookingId(bookingId)
                .build();
    }

    public static NotificationRequest bookingCancelled(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã bị hủy")
                .userUUID(userUUID)
                .message("Đơn đặt hàng mã số" + bookingId + " của bạn đã bị hủy.")
                .type(NotificationType.warning)
                .link("/profile?tab=bookings")
                .event(NotificationEventEnum.BOOKING_CANCELLED)
                .bookingId(bookingId)
                .build();
    }

    public static NotificationRequest bookingCompleted(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã hoàn tất")
                .userUUID(userUUID)
                .message("Đơn đặt hàng mã số" + bookingId + " của bạn đã hoàn tất.")
                .type(NotificationType.success)
                .link("/profile?tab=bookings")
                .event(NotificationEventEnum.BOOKING_COMPLETED)
                .bookingId(bookingId)
                .build();
    }

    public static NotificationRequest newChatMessage(String userUUID, String conversationId) {
        return NotificationRequest.builder()
                .title("Bạn có tin nhắn mới")
                .userUUID(userUUID)
                .message("Bạn có tin nhắn mới")
                .type(NotificationType.info)
                .link("/profile?tab=messages&conversation=" + conversationId)
                .event(NotificationEventEnum.CHAT_MESSAGE)
                .build();
    }

    public static NotificationRequest newChatMessageSendToChoreographer(String userUUID, String conversationId) {
        return NotificationRequest.builder()
                .title("Bạn có tin nhắn mới")
                .userUUID(userUUID)
                .message("Bạn có tin nhắn mới")
                .type(NotificationType.info)
                .link("/choreographers_home?tab=messages&conversation=" + conversationId)
                .event(NotificationEventEnum.CHAT_MESSAGE)
                .build();
    }

    public static NotificationRequest staffApproval(String userUUID, ApprovalAction action) {
        String title = "";
        String message = "";
        NotificationType type = null;
        NotificationEventEnum event = null;

        if (action == ApprovalAction.approve) {
            title = "Yêu cầu phê duyệt đã được chấp nhận";
            message = "Yêu cầu của bạn đã được chấp nhận bởi quản trị viên.";
            type = NotificationType.success;
            event = NotificationEventEnum.STAFF_APPROVED;
        } else if (action == ApprovalAction.reject) {
            title = "Yêu cầu phê duyệt bị từ chối";
            message = "Yêu cầu của bạn đã bị từ chối. Vui lòng kiểm tra lại thông tin.";
            type = NotificationType.warning;
            event = NotificationEventEnum.STAFF_REJECTED;
        }

        return NotificationRequest.builder()
                .title(title)
                .userUUID(userUUID)
                .message(message)
                .type(type)
                .link(null)
                .event(event)
                .build();
    }
}
