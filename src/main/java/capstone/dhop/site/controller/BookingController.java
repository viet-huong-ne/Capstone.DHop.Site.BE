package capstone.dhop.site.controller;

import capstone.dhop.site.dto.response.BookingResponse;
import capstone.dhop.site.service.interfaces.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

@RestController
@RequiredArgsConstructor
@RequestMapping("/booking")
@Tag(name = "Choreography Controller")
public class BookingController {
    private final BookingService bookingService;

    @GetMapping()
    @Operation(summary = "get all booking của choreography")
    public ResponseEntity<ArrayList<BookingResponse>> getChoreographyBookings() {
        return null;
    }

    @PostMapping()
    @Operation(summary = "ds")
    public ResponseEntity<BookingResponse> addChoreographyBooking() {
        return null;
    }
}
