package capstone.dhop.site.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NotificationEventEnum {
    // Booking events
    NEW_BOOKING("NEW_BOOKING"),
    BOOKING_ACCEPTED("BOOKING_ACCEPTED"),
    BOOKING_CANCELLED("BOOKING_CANCELLED"),
    BOOKING_COMPLETED("BOOKING_COMPLETED"),
    BOOKING_REMINDER("BOOKING_REMINDER"),
    BOOKING_UPDATED("BOOKING_UPDATED"),
    BOOKING_PAID("BOOKING_PAID"),
    BOOKING_REJECTED("BOOKING_REJECTED"),

    // Chat events
    CHAT_MESSAGE("CHAT_MESSAGE"),

    // Complain events
    COMPLAIN_CREATED("COMPLAIN_CREATED"),
    COMPLAIN_APPROVED("COMPLAIN_APPROVED"),
    COMPLAIN_DENIED("COMPLAIN_DENIED"),
    COMPLAIN_COMPLETED("COMPLAIN_COMPLETED"),

    // Subscription events
    SUBSCRIPTION_PURCHASED("SUBSCRIPTION_PURCHASED"),
    SUBSCRIPTION_EXPIRED("SUBSCRIPTION_EXPIRED"),
    SUBSCRIPTION_RENEWED("SUBSCRIPTION_RENEWED"),

    // Staff approval events
    STAFF_APPROVED("STAFF_APPROVED"),
    STAFF_REJECTED("STAFF_REJECTED"),

    // Withdraw events
    WITHDRAW_COMPLETED("WITHDRAW_COMPLETED"),
    WITHDRAW_FAILED("WITHDRAW_FAILED"),

    // CHECK IN
    CHECK_IN_COMPLETED("CHECK_IN_COMPLETED"),
    REFUND_BOOKING_INACTIVATED("REFUND_BOOKING_INACTIVATED"),
    ;
    private final String event;

    /**
     * chat
     * /profile?tab=messages&conversation=6927fba961fca039468615b1
     * <br>
     * booking
     * /profile?tab=bookings
     * <br>
     * lịch trình
     * /profile?tab=schedule
     * <br>
     * biên đạo
     * chat
     * /choreographers_home?tab=messages&conversation=6927fba961fca039468615b1
     * <br>
     * booking
     * /choreographers_home?tab=bookings
     * <br>
     * đánh giá
     * /choreographers_home?tab=reviews
     * <br>
     * gói dịch vụ
     * /choreographers_home?tab=subscription
     * <br>
     */
    @Override
    public String toString() {
        return event;
    }
}
