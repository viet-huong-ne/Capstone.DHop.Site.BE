package capstone.dhop.site.dto.response.subscription;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingLimitResponse {
    private Long currentActiveBookings;
    private Integer bookingLimit;
    private Boolean canAcceptNewBooking;
    private String subscriptionName;
    private String message;
}

