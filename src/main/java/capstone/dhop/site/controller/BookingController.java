package capstone.dhop.site.controller;

import static org.springframework.data.domain.PageRequest.of;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.booking.BookingConfirmCompletionRequest;
import capstone.dhop.site.dto.request.booking.ChoreographyBookingRequest;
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
import capstone.dhop.site.model.User;
import capstone.dhop.site.service.interfaces.BookingLimitService;
import capstone.dhop.site.service.interfaces.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/booking")
@Tag(name = "Booking Controller")
class BookingController {
    private final BookingService bookingService;
    private final BookingLimitService bookingLimitService;

    @PatchMapping("/choreographer/status")
    @Operation(summary = "set status cho booking")
    public ResponseEntity<BookingResponse> bookingStatus(Long bookingId, String statusName) {
        BookingResponse response = bookingService.updateStatus(bookingId, statusName);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/choreographer")
    @Operation(summary = "get all booking của choreographer với pagination")
    public ResponseEntity<BookingPageResponse> getChoreographyBookings(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        BookingPageResponse response = bookingService.getChoreographyBooking(status, pageable);
        return ResponseEntity.ok(response);
    }

    private Pageable createPageable(int pageNo, int pageSize, String sortBy) {
        int pageIndex = Math.max(0, pageNo - 1);
        Sort sort = Sort.unsorted();

        if (sortBy != null && !sortBy.isEmpty()) {
            Pattern pattern = Pattern.compile("^([a-zA-Z0-9_.]+)(,)?(ASC|DESC)?$");
            Matcher matcher = pattern.matcher(sortBy);

            if (matcher.find()) {
                String direction = matcher.group(3);
                if ("ASC".equalsIgnoreCase(direction)) {
                    sort = Sort.by(Sort.Direction.ASC, matcher.group(1));
                } else if ("DESC".equalsIgnoreCase(direction)) {
                    sort = Sort.by(Sort.Direction.DESC, matcher.group(1));
                }
            }
        }

        return of(pageIndex, pageSize, sort);
    }

    @GetMapping("/{bookingId}")
    @Operation(summary = "get booking theo bookingId")
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable Long bookingId) {
        Booking booking = bookingService.getBookingById(bookingId);
        BookingResponse response = BookingResponse.convert(booking);

        // Xác định provider (dancer/choreographer) để set cờ canAccept*
        User providerUser = null;
        if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
            providerUser = booking.getDancer().getUser();
        } else if (booking.getChoreography() != null
                && booking.getChoreography().getUser() != null) {
            providerUser = booking.getChoreography().getUser();
        }

        if (providerUser != null) {
            boolean canAccept = bookingLimitService.canAcceptNewBooking(providerUser);
            response.setCanAcceptNewBooking(canAccept);
            response.setCanAcceptBooking(canAccept);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/dancers")
    @Operation(summary = "get all booking dancer dành cho khách hàng hiện tại với pagination")
    public ResponseEntity<DancerBookingPageResponse> getDancerBookingsForCustomer(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        DancerBookingPageResponse response = bookingService.getDancerBookingsForCustomer(status, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/dancers/schedules")
    @Operation(summary = "Lấy tất cả lịch của các booking nhóm nhảy mà khách hàng đã đặt")
    public ResponseEntity<List<DancerBookingScheduleResponse>> getDancerBookingSchedules() {
        return ResponseEntity.ok(bookingService.getDancerBookingSchedulesForCustomer());
    }

    @GetMapping()
    public ResponseEntity<List<BookingResponse>> getAllBookings(@RequestParam(required = false) Long bookingId) {
        return ResponseEntity.ok(bookingService.getAllBooking(bookingId));
    }

    @PostMapping("/choreographer/total-price")
    public ResponseEntity<TotalPriceResponse> getChoreographerBookingTotalPrice(
            @Valid @RequestBody ChoreographyBookingRequest request) {
        return ResponseEntity.ok(bookingService.getChoreographerBookingTotalPrice(request));
    }

    @PostMapping("/dancers/total-price")
    @Operation(summary = "Tính giá trước khi tạo booking cho dancer")
    public ResponseEntity<TotalPriceResponse> getDancerBookingTotalPrice(
            @Valid @RequestBody DancerBookingPriceRequest request) {
        return ResponseEntity.ok(bookingService.getDancerBookingTotalPrice(request));
    }

    @PostMapping("/choreographer")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "booking dành cho choreographer")
    public ResponseEntity<BookingResponse> addChoreographyBooking(
            @Valid @RequestBody ChoreographyBookingRequest request) {
        BookingResponse bookingResponse = bookingService.createChoreographyBooking(request);
        return ResponseEntity.status(201).body(bookingResponse);
    }

    @PostMapping("/dancers")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "khách hàng đặt dịch vụ cho nhóm nhảy")
    public ResponseEntity<DancerBookingCreateResponse> createBookingRequestForDancers(
            @Valid @RequestBody DancerBookingCreateRequest request) {
        DancerBookingCreateResponse response = bookingService.createBookingForDancer(request);
        return ResponseEntity.status(201).body(response);
    }

    @PatchMapping("/cancel")
    @Operation(summary = "Huỷ Booking khi đang đợi duyệt")
    public ResponseEntity<BookingCancelResponse> cancelBooking(@RequestParam Long bookingId) {
        return ResponseEntity.ok(bookingService.cancelWhenPending(bookingId));
    }

    @GetMapping("/{bookingId}/qr-code")
    @Operation(summary = "Tạo QR code cho quy trình xác nhận hoàn thành công việc")
    public ResponseEntity<ResponseData> generateQrCodeForWorkCompletion(@PathVariable Long bookingId) {
        BookingQrCodeResponse response = bookingService.generateQrCodeForWorkCompletion(bookingId);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }

    @PostMapping("/confirm-completion")
    @Operation(summary = "Khách hàng xác nhận hoàn thành booking (với rating và comment)")
    public ResponseEntity<ResponseData> confirmBookingCompletion(
            @Valid @RequestBody BookingConfirmCompletionRequest request) {
        BookingConfirmCompletionResponse response = bookingService.confirmBookingCompletion(request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("Thành công")
                .result(response)
                .build());
    }
}
