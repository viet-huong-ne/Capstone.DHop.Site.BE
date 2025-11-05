package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.choreographer.ChoreographyBookingRequest;
import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.booking.TotalPriceResponse;

import java.util.List;

public interface BookingService {
    BookingResponse updateStatus(Long bookingId, String status);

    List<BookingResponse> getChoreographyBooking();

    List<BookingResponse> getAllBooking(Long id);

    BookingResponse createChoreographyBooking(ChoreographyBookingRequest request);

    void cancelWhenPending(Long bookingId);

    TotalPriceResponse getChoreographerBookingTotalPrice(ChoreographyBookingRequest request);
}
