package capstone.dhop.site.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NotificationEventEnum {
    NEW_MESSAGE("NEW_MESSAGE"),
    NEW_BOOKING("NEW_BOOKING"),
    BOOKING_ACCEPTED("BOOKING_ACCEPTED"),
    BOOKING_CANCELLED("BOOKING_CANCELLED"),
    BOOKING_COMPLETED("BOOKING_COMPLETED");

    private final String event;

    @Override
    public String toString() {
        return event;
    }
}
