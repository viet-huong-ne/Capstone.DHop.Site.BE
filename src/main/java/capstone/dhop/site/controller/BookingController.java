package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.choreographer.ChoreographyBookingRequest;
import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.booking.TotalPriceResponse;
import capstone.dhop.site.service.interfaces.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/booking")
@Tag(name = "Booking Controller")
class BookingController {
    private final BookingService bookingService;

    @GetMapping("/choreographer/status")
    @Operation(summary = "set status cho booking")
    public ResponseEntity<BookingResponse> bookingStatus(Long bookingId, String statusName) {
        BookingResponse response = bookingService.updateStatus(bookingId, statusName);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/choreographer")
    @Operation(summary = "get all booking của choreography")
    public ResponseEntity<List<BookingResponse>> getChoreographyBookings() {
        return ResponseEntity.ok(bookingService.getChoreographyBooking());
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

    @PostMapping("/choreographer")
    @PreAuthorize("hasRole('ROLE_USER')")
    @Operation(summary = "booking dành cho choreographer")
    public ResponseEntity<BookingResponse> addChoreographyBooking(
            @Valid @RequestBody ChoreographyBookingRequest request) {
        BookingResponse bookingResponse = bookingService.createChoreographyBooking(request);
        return ResponseEntity.ok(bookingResponse);
    }

    @PatchMapping("/cancel")
    @Operation(summary = "Huỷ Booking khi đang đợi duyệt")
    public ResponseEntity<Void> cancelBooking(@RequestParam Long bookingId) {
        bookingService.cancelWhenPending(bookingId);
        return ResponseEntity.noContent().build();
    }
}
