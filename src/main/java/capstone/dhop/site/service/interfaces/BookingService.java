package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.choreographer.ChoreographyBookingRequest;
import capstone.dhop.site.dto.response.booking.BookingResponse;

public interface BookingService {
    void updateStatus(Long bookingId, String status);

    BookingResponse createChoreography(ChoreographyBookingRequest request);
}
