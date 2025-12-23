package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.booking.BookingConfirmCompletionRequest;
import capstone.dhop.site.dto.request.booking.ChoreographyBookingRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingAcceptRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingCreateRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingPriceRequest;
import capstone.dhop.site.dto.response.booking.BookingCancelResponse;
import capstone.dhop.site.dto.response.booking.BookingConfirmCompletionResponse;
import capstone.dhop.site.dto.response.booking.BookingPageResponse;
import capstone.dhop.site.dto.response.booking.BookingQrCodeResponse;
import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingCreateResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingPageResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingScheduleResponse;
import capstone.dhop.site.dto.response.booking.TotalPriceResponse;
import capstone.dhop.site.model.Booking;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface BookingService {
    BookingResponse updateStatus(Long bookingId, String status);

    /**
     * Dancer accept booking và assign crew members (PENDING → ACTIVATE)
     */
    BookingResponse acceptDancerBooking(DancerBookingAcceptRequest request);

    List<BookingResponse> getChoreographyBooking();

    List<BookingResponse> getChoreographyBooking(String status);

    BookingPageResponse getChoreographyBooking(String status, Pageable pageable);

    List<DancerBookingResponse> getDancerBooking();

    List<DancerBookingResponse> getDancerBooking(String status);

    DancerBookingPageResponse getDancerBooking(String status, Pageable pageable);

    List<DancerBookingResponse> getDancerBookingsForCustomer();

    DancerBookingPageResponse getDancerBookingsForCustomer(String status, Pageable pageable);

    DancerBookingCreateResponse createBookingForDancer(DancerBookingCreateRequest request);

    List<BookingResponse> getAllBooking(Long id);

    BookingResponse createChoreographyBooking(ChoreographyBookingRequest request);

    BookingCancelResponse cancelWhenPending(Long bookingId);

    Booking getBookingById(Long bookingId);

    TotalPriceResponse getChoreographerBookingTotalPrice(ChoreographyBookingRequest request);

    TotalPriceResponse getDancerBookingTotalPrice(DancerBookingPriceRequest request);

    BookingQrCodeResponse generateQrCodeForWorkCompletion(Long bookingId);

    BookingConfirmCompletionResponse confirmBookingCompletion(BookingConfirmCompletionRequest request);

    List<DancerBookingScheduleResponse> getDancerBookingSchedulesForCustomer();
}
