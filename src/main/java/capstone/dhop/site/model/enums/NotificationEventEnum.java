package capstone.dhop.site.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NotificationEventEnum {
    NEW_BOOKING("NEW_BOOKING"),
    BOOKING_ACCEPTED("BOOKING_ACCEPTED"),
    BOOKING_CANCELLED("BOOKING_CANCELLED"),
    BOOKING_COMPLETED("BOOKING_COMPLETED"),
    CHAT_MESSAGE("CHAT_MESSAGE"),
    STAFF_APPROVED("STAFF_APPROVED"),
    STAFF_REJECTED("STAFF_REJECTED");

    private final String event;

    /*
    TODO: add more events
        mua cacs gois
        thanh toans
    * */
    @Override
    public String toString() {
        return event;
    }
}
