package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.booking.BookingConfirmCompletionRequest;
import capstone.dhop.site.dto.request.booking.ChoreographyBookingRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingAcceptRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingCreateRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingPriceRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingRejectRequest;
import capstone.dhop.site.dto.request.booking.ChoreographyBookingUpdateRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingUpdateRequest;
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

    BookingCancelResponse choreographyCancelWhenPending(Long bookingId);

    Booking getBookingById(Long bookingId);

    /**
     * Lấy chi tiết một booking theo ID và map sang BookingResponse.
     *
     * <p>Method này thực hiện mapping DTO bên trong transactional context để tránh
     * LazyInitializationException khi truy cập các quan hệ lazy (Status, TrainingSession,
     * Feedback, Crew, v.v.) sau khi session đã đóng.
     *
     * @param bookingId ID của booking cần lấy chi tiết
     * @return BookingResponse đã được map đầy đủ
     */
    BookingResponse getBookingDetailById(Long bookingId);

    TotalPriceResponse getChoreographerBookingTotalPrice(ChoreographyBookingRequest request);

    TotalPriceResponse getDancerBookingTotalPrice(DancerBookingPriceRequest request);

    BookingQrCodeResponse generateQrCodeForWorkCompletion(Long bookingId);

    BookingConfirmCompletionResponse confirmBookingCompletion(BookingConfirmCompletionRequest request);

    List<DancerBookingScheduleResponse> getDancerBookingSchedulesForCustomer();

    /**
     * Customer cập nhật booking DANCER (chỉ khi chưa thanh toán và status = PENDING)
     */
    BookingResponse updateDancerBooking(Long bookingId, DancerBookingUpdateRequest request);

    /**
     * Customer cập nhật booking CHOREOGRAPHER (chỉ khi chưa thanh toán và status = PENDING)
     * Chỉ cho phép update thông tin học viên và địa chỉ
     */
    BookingResponse updateChoreographyBooking(Long bookingId, ChoreographyBookingUpdateRequest request);

    /**
     * Customer thanh toán booking
     *
     * @param bookingId ID của booking cần thanh toán (từ path parameter)
     */
    BookingResponse payBooking(Long bookingId);

    /**
     * Dancer reject booking (có thể reject cả khi đã thanh toán, sẽ refund 100%)
     */
    BookingResponse rejectDancerBooking(DancerBookingRejectRequest request);
}
