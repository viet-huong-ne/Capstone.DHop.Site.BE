package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.ChoreographyBookingRequest;
import capstone.dhop.site.dto.response.BookingResponse;
import capstone.dhop.site.dto.response.ChoreographyBookingResponse;
import capstone.dhop.site.model.Choreography;

public interface BookingService {
    void updateStatus(Long bookingId, String status);

    BookingResponse createChoreography(ChoreographyBookingRequest request);
}
