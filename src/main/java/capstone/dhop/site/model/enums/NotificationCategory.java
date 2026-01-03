package capstone.dhop.site.model.enums;

public enum NotificationCategory {
    BOOKING("BOOKING", "Thông báo về đơn đặt"),
    CHAT("CHAT", "Thông báo tin nhắn"),
    COMPLAIN("COMPLAIN", "Thông báo khiếu nại"),
    SUBSCRIPTION("SUBSCRIPTION", "Thông báo gói đăng ký"),
    STAFF_APPROVAL("STAFF_APPROVAL", "Thông báo phê duyệt"),
    BOOKING_CHOREOGRAPHER("BOOKING_CHOREOGRAPHER", "Thông báo về check in thành công");

    private final String code;
    private final String description;

    NotificationCategory(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    // Map từ NotificationEventEnum sang Category
    public static NotificationCategory fromEvent(NotificationEventEnum event) {
        if (event == null) return null;
        return switch (event) {
            case NEW_BOOKING,
                    BOOKING_ACCEPTED,
                    BOOKING_CANCELLED,
                    BOOKING_COMPLETED,
                    BOOKING_REMINDER,
                    BOOKING_UPDATED,
                    BOOKING_PAID,
                    BOOKING_REJECTED,
                    REFUND_BOOKING_INACTIVATED -> BOOKING;
            case CHAT_MESSAGE -> CHAT;
            case COMPLAIN_CREATED, COMPLAIN_APPROVED, COMPLAIN_DENIED, COMPLAIN_COMPLETED -> COMPLAIN;
            case SUBSCRIPTION_PURCHASED, SUBSCRIPTION_EXPIRED, SUBSCRIPTION_RENEWED -> SUBSCRIPTION;
            case STAFF_APPROVED, STAFF_REJECTED -> STAFF_APPROVAL;
            case WITHDRAW_COMPLETED -> null;
            case WITHDRAW_FAILED -> null;
            case CHECK_IN_COMPLETED -> BOOKING_CHOREOGRAPHER;
        };
    }
}
