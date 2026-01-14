package capstone.dhop.site.mapper;

import static capstone.dhop.site.model.enums.NotificationEventEnum.CHECK_IN_COMPLETED;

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
            if (link != null && link.contains("conversation=")) {
                String conversationId = link.substring(link.indexOf("conversation=") + "conversation=".length());
                builder.conversationId(conversationId);
            }
        }

        if (category == NotificationCategory.COMPLAIN) {
            // Ưu tiên dùng complainId từ field, nếu không có thì extract từ link
            if (notification.getComplainId() != null) {
                builder.complainId(notification.getComplainId());
            } else {
                String link = notification.getLink();
                if (link != null && link.contains("/complain/")) {
                    String complainId = link.substring(link.lastIndexOf("/complain/") + 10);
                    builder.complainId(complainId);
                } else if (notification.getBookingId() != null) {
                    // Fallback: dùng bookingId nếu không có complainId
                    builder.complainId(notification.getBookingId());
                }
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
                .message("Đơn đặt hàng mã số " + bookingId + " của bạn đã được chấp nhận.")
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

    public static NotificationRequest refundForBookingCancelled(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Trả tiền cho booking bị huỷ")
                .userUUID(userUUID)
                .message("Đơn đặt hàng mã số " + bookingId + " của bạn đã bị hủy. Và nhận lại tiền")
                .type(NotificationType.info)
                .link("/profile?tab=bookings")
                .event(NotificationEventEnum.REFUND_BOOKING_INACTIVATED)
                .bookingId(bookingId)
                .build();
    }

    public static NotificationRequest bookingAutoCancelledForCustomer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã bị tự động hủy")
                .userUUID(userUUID)
                .message(
                        "Đơn đặt hàng mã số " + bookingId
                                + " đã bị tự động hủy vì nhóm nhảy chưa bắt đầu làm việc trong 16 tiếng. Tiền đã được hoàn lại vào ví của bạn.")
                .type(NotificationType.warning)
                .link("/profile?tab=bookings")
                .event(NotificationEventEnum.BOOKING_CANCELLED)
                .bookingId(bookingId)
                .build();
    }

    public static NotificationRequest bookingAutoCancelledForDancer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã bị tự động hủy")
                .userUUID(userUUID)
                .message("Đơn đặt hàng mã số " + bookingId
                        + " đã bị tự động hủy vì bạn chưa bắt đầu làm việc trong 16 tiếng kể từ khi chấp nhận đơn.")
                .type(NotificationType.warning)
                .link("/dance-crew-home?tab=bookings")
                .event(NotificationEventEnum.BOOKING_CANCELLED)
                .bookingId(bookingId)
                .build();
    }

    /**
     * Notification khi booking PENDING bị tự động hủy sau 12h (chưa được xác nhận)
     */
    public static NotificationRequest bookingPendingAutoCancelledForCustomer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã bị tự động hủy")
                .userUUID(userUUID)
                .message(
                        "Đơn đặt hàng mã số " + bookingId
                                + " đã bị tự động hủy vì chưa được xác nhận trong 12 tiếng. Tiền đã được hoàn lại vào ví của bạn.")
                .type(NotificationType.warning)
                .link("/profile?tab=bookings")
                .event(NotificationEventEnum.BOOKING_CANCELLED)
                .bookingId(bookingId)
                .build();
    }

    /**
     * Notification khi booking PENDING bị tự động hủy sau 12h cho provider (dancer/choreographer)
     */
    public static NotificationRequest bookingPendingAutoCancelledForProvider(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã bị tự động hủy")
                .userUUID(userUUID)
                .message("Đơn đặt hàng mã số " + bookingId + " đã bị tự động hủy vì chưa được xác nhận trong 12 tiếng.")
                .type(NotificationType.warning)
                .link("/profile?tab=bookings")
                .event(NotificationEventEnum.BOOKING_CANCELLED)
                .bookingId(bookingId)
                .build();
    }

    public static NotificationRequest bookingActivateReminderForDancer(
            Long bookingId, String userUUID, long hoursPassed) {
        return NotificationRequest.builder()
                .title("Nhắc bạn bắt đầu đơn")
                .userUUID(userUUID)
                .message("Đơn #" + bookingId + " đã kích hoạt được " + hoursPassed
                        + " giờ, hãy chuyển sang trạng thái đang thực hiện.")
                .type(NotificationType.warning)
                .link("/dance-crew-home?tab=bookings")
                .event(NotificationEventEnum.BOOKING_REMINDER)
                .bookingId(bookingId)
                .build();
    }

    public static NotificationRequest bookingActivateReminderForCustomer(
            Long bookingId, String userUUID, long hoursPassed) {
        return NotificationRequest.builder()
                .title("Đơn đang chờ nhóm nhảy bắt đầu")
                .userUUID(userUUID)
                .message("Đơn #" + bookingId + " đã được chấp nhận " + hoursPassed + " giờ, nhóm nhảy sẽ sớm bắt đầu.")
                .type(NotificationType.info)
                .link("/profile?tab=bookings")
                .event(NotificationEventEnum.BOOKING_REMINDER)
                .bookingId(bookingId)
                .build();
    }

    public static NotificationRequest bookingCompleted(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã hoàn tất")
                .userUUID(userUUID)
                .message("Đơn đặt hàng mã số " + bookingId + " của bạn đã hoàn tất.")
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

    public static NotificationRequest newChatMessageForDancer(String userUUID, String conversationId) {
        return NotificationRequest.builder()
                .title("Bạn có tin nhắn mới")
                .userUUID(userUUID)
                .message("Bạn có tin nhắn mới")
                .type(NotificationType.info)
                .link("/dance-crew-home?tab=messages")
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

    // ====== Dancer Booking Notifications ======

    /**
     * Notification khi customer tạo booking cho dancer
     */
    public static NotificationRequest customerCreateNewBookingForDancer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Bạn có đơn đặt mới")
                .userUUID(userUUID)
                .message("Một khách hàng vừa đặt đơn số " + bookingId + " cho nhóm nhảy của bạn")
                .type(NotificationType.info)
                .link("/dance-crew-home?tab=bookings")
                .event(NotificationEventEnum.NEW_BOOKING)
                .bookingId(bookingId)
                .build();
    }

    /**
     * Notification khi dancer chấp nhận booking
     */
    public static NotificationRequest dancerAcceptedBookingForCustomer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã được chấp nhận")
                .userUUID(userUUID)
                .message("Đơn đặt hàng mã số " + bookingId + " của bạn đã được nhóm nhảy chấp nhận")
                .type(NotificationType.success)
                .link("/dance-crew-home?tab=bookings")
                .event(NotificationEventEnum.BOOKING_ACCEPTED)
                .bookingId(bookingId)
                .build();
    }

    /**
     * Notification khi dancer từ chối booking
     */
    public static NotificationRequest dancerRejectedBookingForCustomer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã bị từ chối")
                .userUUID(userUUID)
                .message("Đơn đặt hàng mã số " + bookingId + " đã bị nhóm nhảy từ chối")
                .type(NotificationType.warning)
                .link("/profile?tab=bookings&bookingId=" + bookingId)
                .event(NotificationEventEnum.BOOKING_CANCELLED)
                .bookingId(bookingId)
                .build();
    }

    /**
     * Notification khi dancer bắt đầu làm việc
     */
    public static NotificationRequest dancerStartedWorkForCustomer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Nhóm nhảy đã bắt đầu làm việc")
                .userUUID(userUUID)
                .message("Nhóm nhảy đã bắt đầu thực hiện đơn hàng mã số " + bookingId)
                .type(NotificationType.info)
                .link("/profile?tab=bookings&bookingId=" + bookingId)
                .event(NotificationEventEnum.BOOKING_ACCEPTED)
                .bookingId(bookingId)
                .build();
    }

    /**
     * Notification khi dancer hoàn thành công việc (chờ customer xác nhận)
     */
    public static NotificationRequest dancerCompletedWorkForCustomer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Nhóm nhảy đã hoàn thành công việc")
                .userUUID(userUUID)
                .message("Nhóm nhảy đã hoàn thành đơn hàng mã số " + bookingId + ". Vui lòng xác nhận hoàn thành")
                .type(NotificationType.success)
                .link("/booking/" + bookingId + "/confirm")
                .event(NotificationEventEnum.BOOKING_COMPLETED)
                .bookingId(bookingId)
                .build();
    }

    public static NotificationRequest withdrawalNotification(ApprovalAction action, String userUUID) {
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

    // ====== Complain Notifications ======

    /**
     * Notification khi tạo complain (gửi cho staff)
     */
    public static NotificationRequest complainCreatedForStaff(Long complainId, Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Có khiếu nại mới")
                .userUUID(userUUID)
                .message("Có khiếu nại mới về đơn hàng mã số " + bookingId)
                .type(NotificationType.warning)
                .link("/admin/complains?complainId=" + complainId)
                .event(NotificationEventEnum.COMPLAIN_CREATED)
                .bookingId(bookingId)
                .complainId(complainId)
                .build();
    }

    /**
     * Notification khi tạo complain (gửi cho đối tượng bị khiếu nại - dancer/choreographer)
     */
    public static NotificationRequest complainCreatedForProvider(Long complainId, Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Bạn có khiếu nại mới")
                .userUUID(userUUID)
                .message("Có khiếu nại về đơn hàng mã số " + bookingId + " của bạn")
                .type(NotificationType.warning)
                .link("/complain/booking/" + bookingId)
                .event(NotificationEventEnum.COMPLAIN_CREATED)
                .bookingId(bookingId)
                .complainId(complainId)
                .build();
    }

    /**
     * Notification khi staff approve complain (gửi cho người tạo complain)
     */
    public static NotificationRequest complainApprovedForUser(Long complainId, Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Khiếu nại đã được chấp nhận")
                .userUUID(userUUID)
                .message("Khiếu nại về đơn hàng mã số " + bookingId + " đã được chấp nhận và đang được xử lý")
                .type(NotificationType.success)
                .link("/complain/booking/" + bookingId)
                .event(NotificationEventEnum.COMPLAIN_APPROVED)
                .bookingId(bookingId)
                .complainId(complainId)
                .build();
    }

    /**
     * Notification khi staff deny complain (gửi cho người tạo complain)
     */
    public static NotificationRequest complainDeniedForUser(Long complainId, Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Khiếu nại đã bị từ chối")
                .userUUID(userUUID)
                .message("Khiếu nại về đơn hàng mã số " + bookingId + " đã bị từ chối")
                .type(NotificationType.warning)
                .link("/complain/booking/" + bookingId)
                .event(NotificationEventEnum.COMPLAIN_DENIED)
                .bookingId(bookingId)
                .complainId(complainId)
                .build();
    }

    /**
     * Notification khi staff complete complain (gửi cho người tạo complain)
     */
    public static NotificationRequest complainCompletedForUser(Long complainId, Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Khiếu nại đã được giải quyết")
                .userUUID(userUUID)
                .message("Khiếu nại về đơn hàng mã số " + bookingId + " đã được giải quyết")
                .type(NotificationType.success)
                .link("/complain/booking/" + bookingId)
                .event(NotificationEventEnum.COMPLAIN_COMPLETED)
                .bookingId(bookingId)
                .complainId(complainId)
                .build();
    }

    /**
     * Notification khi user cancel complain (gửi cho staff)
     */
    public static NotificationRequest complainCancelledForStaff(Long complainId, Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Khiếu nại đã được hủy")
                .userUUID(userUUID)
                .message("Khiếu nại về đơn hàng mã số " + bookingId + " đã được người dùng hủy")
                .type(NotificationType.info)
                .link("/admin/complains?complainId=" + complainId)
                .event(NotificationEventEnum.COMPLAIN_DENIED)
                .bookingId(bookingId)
                .complainId(complainId)
                .build();
    }

    // ====== Choreographer Booking Reminder Notifications ======

    /**
     * Notification nhắc nhở cho customer về session sắp tới của choreographer booking
     */
    public static NotificationRequest choreographerBookingReminderForCustomer(
            Long bookingId, String userUUID, long hoursBefore, java.time.LocalDateTime sessionTime) {
        String timeStr = sessionTime.format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
        return NotificationRequest.builder()
                .title("Nhắc nhở buổi tập sắp tới")
                .userUUID(userUUID)
                .message("Buổi tập đầu tiên của đơn hàng mã số " + bookingId + " sẽ diễn ra sau " + hoursBefore
                        + " tiếng (lúc " + timeStr + "). Vui lòng chuẩn bị sẵn sàng.")
                .type(NotificationType.info)
                .link("/profile?tab=bookings&bookingId=" + bookingId)
                .event(NotificationEventEnum.BOOKING_REMINDER)
                .bookingId(bookingId)
                .build();
    }

    /**
     * Notification nhắc nhở cho choreographer về session sắp tới
     */
    public static NotificationRequest choreographerBookingReminderForChoreographer(
            Long bookingId, String userUUID, long hoursBefore, java.time.LocalDateTime sessionTime) {
        String timeStr = sessionTime.format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
        return NotificationRequest.builder()
                .title("Nhắc nhở buổi tập sắp tới")
                .userUUID(userUUID)
                .message("Buổi tập đầu tiên của đơn hàng mã số " + bookingId + " sẽ diễn ra sau " + hoursBefore
                        + " tiếng (lúc " + timeStr + "). Vui lòng chuẩn bị sẵn sàng.")
                .type(NotificationType.info)
                .link("/choreographers_home?tab=bookings&bookingId=" + bookingId)
                .event(NotificationEventEnum.BOOKING_REMINDER)
                .bookingId(bookingId)
                .build();
    }

    public static NotificationRequest choreographerCheckIn(String userUUID, Long bookingId) {
        return NotificationRequest.builder()
                .title("Biên đạo check-in thành công")
                .message("Biên đạo check-in thành công")
                .type(NotificationType.success)
                .link("/profile?tab=bookings")
                .userUUID(userUUID)
                .event(CHECK_IN_COMPLETED)
                .bookingId(bookingId)
                .build();
    }

    /**
     * Notification khi customer cập nhật booking (gửi cho Dancer)
     */
    public static NotificationRequest bookingUpdatedForDancer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã được cập nhật")
                .userUUID(userUUID)
                .message("Khách hàng đã cập nhật thông tin đơn hàng mã số " + bookingId)
                .type(NotificationType.info)
                .link("/dance-crew-home?tab=bookings&bookingId=" + bookingId)
                .event(NotificationEventEnum.BOOKING_UPDATED)
                .bookingId(bookingId)
                .build();
    }

    /**
     * Notification khi customer cập nhật booking (gửi cho Choreographer)
     */
    public static NotificationRequest bookingUpdatedForChoreographer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã được cập nhật")
                .userUUID(userUUID)
                .message("Khách hàng đã cập nhật thông tin đơn hàng mã số " + bookingId)
                .type(NotificationType.info)
                .link("/choreographer-home?tab=bookings&bookingId=" + bookingId)
                .event(NotificationEventEnum.BOOKING_UPDATED)
                .bookingId(bookingId)
                .build();
    }

    /**
     * Notification khi customer thanh toán booking (gửi cho Dancer)
     */
    public static NotificationRequest bookingPaidForDancer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã được thanh toán")
                .userUUID(userUUID)
                .message("Khách hàng đã thanh toán đơn hàng mã số " + bookingId
                        + ". Bạn có thể chấp nhận và assign crew")
                .type(NotificationType.success)
                .link("/dance-crew-home?tab=bookings&bookingId=" + bookingId)
                .event(NotificationEventEnum.BOOKING_PAID)
                .bookingId(bookingId)
                .build();
    }

    /**
     * Notification khi customer thanh toán booking (gửi cho Choreographer)
     */
    public static NotificationRequest bookingPaidForChoreographer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã được thanh toán")
                .userUUID(userUUID)
                .message("Khách hàng đã thanh toán đơn hàng mã số " + bookingId
                        + ". Bạn có thể chấp nhận booking")
                .type(NotificationType.success)
                .link("/choreographer-home?tab=bookings&bookingId=" + bookingId)
                .event(NotificationEventEnum.BOOKING_PAID)
                .bookingId(bookingId)
                .build();
    }

    /**
     * Notification khi Dancer reject booking (gửi cho Customer)
     */
    public static NotificationRequest bookingRejectedForCustomer(Long bookingId, String userUUID) {
        return NotificationRequest.builder()
                .title("Đơn hàng đã bị từ chối")
                .userUUID(userUUID)
                .message("Đơn đặt hàng mã số " + bookingId
                        + " đã bị nhóm nhảy từ chối. Tiền đã được hoàn lại vào ví của bạn")
                .type(NotificationType.warning)
                .link("/profile?tab=bookings&bookingId=" + bookingId)
                .event(NotificationEventEnum.BOOKING_REJECTED)
                .bookingId(bookingId)
                .build();
    }
}
