package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.choreographer.ChoreographyBookingRequest;
import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.service.interfaces.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequiredArgsConstructor
@RequestMapping("/booking")
@Tag(name = "Booking Controller")
public class BookingController {
    private final BookingService bookingService;

    @GetMapping()
    @Operation(summary = "get all booking của choreography")
    public ResponseEntity<ArrayList<BookingResponse>> getChoreographyBookings() {
        return null;
    }

    @PostMapping()
    @Operation(summary = "booking dành cho choreography")
    public ResponseEntity<BookingResponse> addChoreographyBooking(
            @Valid @RequestBody ChoreographyBookingRequest request) {
        BookingResponse bookingResponse = bookingService.createChoreography(request);

        return null;
    }
}
