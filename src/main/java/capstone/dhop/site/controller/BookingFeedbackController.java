package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.BookingFeedbackRequest;
import capstone.dhop.site.dto.request.UpdateBookingFeedbackRequest;
import capstone.dhop.site.dto.response.BookingFeedbackResponse;
import capstone.dhop.site.service.interfaces.BookingFeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.function.EntityResponse;

import java.util.ArrayList;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bookingfeedback")
@Tag(name = "Booking Feedback")
public class BookingFeedbackController {
    private final BookingFeedbackService bookingFeedbackService;
    @GetMapping()
    @Operation(summary = "Lấy toàn bộ Feedback")
    public ResponseEntity<ArrayList<BookingFeedbackResponse>> getBookingFeedback(@RequestParam(required = false) Long bookingId){
        ArrayList<BookingFeedbackResponse> response = bookingFeedbackService.getAllBookingFeedback(bookingId);
        return ResponseEntity.ok(response);
    }
    @PostMapping()
    @Operation(summary = "Tạo FeedBack")
    public ResponseEntity<BookingFeedbackResponse> createBookingFeedback(@Valid @RequestBody BookingFeedbackRequest bookingFeedbackRequest){
        BookingFeedbackResponse response = bookingFeedbackService.addFeedback(bookingFeedbackRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PatchMapping()
    @Operation(summary = "Edit FeedBack")
    public ResponseEntity<BookingFeedbackResponse> updateBookingFeedback(@RequestBody UpdateBookingFeedbackRequest request){
        BookingFeedbackResponse response = bookingFeedbackService.updateFeedback(request);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping()
    @Operation(summary = "Delete Feedback")
    public ResponseEntity<Void> deleteBookingFeedback(@RequestParam Long id){
        bookingFeedbackService.deleteFeedback(id);
        return ResponseEntity.noContent().build();
    }
}
