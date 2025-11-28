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
    ;
    private final String event;

    @Override
    public String toString() {
        return event;
    }
}
