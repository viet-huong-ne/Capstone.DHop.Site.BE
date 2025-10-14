package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.booking.BookingFeedbackRequest;
import capstone.dhop.site.dto.request.booking.UpdateBookingFeedbackRequest;
import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;
import capstone.dhop.site.service.interfaces.BookingFeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bookingfeedback")
@Tag(name = "Booking Feedback Controller")
public class BookingFeedbackController {
    private final BookingFeedbackService bookingFeedbackService;

    @GetMapping()
    @Operation(summary = "Lấy toàn bộ Feedback")
    public ResponseEntity<ArrayList<BookingFeedbackResponse>> getBookingFeedback(
            @RequestParam(required = false) Long bookingId) {
        ArrayList<BookingFeedbackResponse> response = bookingFeedbackService.getAllBookingFeedback(bookingId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-booking")
    @Operation(summary = "Lấy 1 feedback theo bookingId")
    public ResponseEntity<BookingFeedbackResponse> getBookingFeedbackByBookingId(@RequestParam Long bookingId) {
        BookingFeedbackResponse response = bookingFeedbackService.getBookingFeedbackByBookingId(bookingId);
        return ResponseEntity.ok(response);
    }

    // removed duplicate endpoint fetching by id

    @PostMapping()
    @Operation(summary = "Tạo FeedBack")
    public ResponseEntity<BookingFeedbackResponse> createBookingFeedback(
            @Valid @RequestBody BookingFeedbackRequest bookingFeedbackRequest) {
        BookingFeedbackResponse response = bookingFeedbackService.addFeedback(bookingFeedbackRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping()
    @Operation(summary = "Edit FeedBack")
    public ResponseEntity<BookingFeedbackResponse> updateBookingFeedback(
            @RequestBody UpdateBookingFeedbackRequest request) {
        BookingFeedbackResponse response = bookingFeedbackService.updateFeedback(request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping()
    @Operation(summary = "Delete Feedback")
    public ResponseEntity<Void> deleteBookingFeedback(@RequestParam Long id) {
        bookingFeedbackService.deleteFeedback(id);
        return ResponseEntity.noContent().build();
    }
}
