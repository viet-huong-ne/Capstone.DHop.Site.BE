package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.booking.ChoreographyBookingRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingCreateRequest;
import capstone.dhop.site.dto.request.customer.CustomerConfirmBookingRequest;
import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingCreateResponse;
import capstone.dhop.site.dto.response.booking.TotalPriceResponse;
import capstone.dhop.site.dto.response.customer.CustomerConfirmBookingResponse;
import capstone.dhop.site.dto.response.customer.CustomerQrCodeResponse;
import capstone.dhop.site.model.Booking;
import java.util.List;

public interface BookingService {
    BookingResponse updateStatus(Long bookingId, String status);

    List<BookingResponse> getChoreographyBooking();

    List<BookingResponse> getDancerBooking();

    DancerBookingCreateResponse createBookingForDancer(DancerBookingCreateRequest request);

    List<BookingResponse> getAllBooking(Long id);

    BookingResponse createChoreographyBooking(ChoreographyBookingRequest request);

    void cancelWhenPending(Long bookingId);

    Booking getBookingById(Long bookingId);

    TotalPriceResponse getChoreographerBookingTotalPrice(ChoreographyBookingRequest request);

    CustomerQrCodeResponse generateQrCodeForWorkCompletion(Long bookingId);

    CustomerConfirmBookingResponse confirmBookingCompletion(CustomerConfirmBookingRequest request);
}
