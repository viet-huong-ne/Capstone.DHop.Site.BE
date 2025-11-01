package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.complain.ComplainRequest;
import capstone.dhop.site.dto.response.complain.ComplainResponse;
import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.service.interfaces.ComplainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/complain")
@Tag(name = "Complain Controller")
public class ComplainController {
    private final ComplainService complainService;

    @PostMapping("/create-booking-complain")
    @Operation(summary = "Create complain for booking")
    public ResponseEntity<ComplainResponse> createBookingComplain(@RequestBody ComplainRequest complainRequest) {
        return ResponseEntity.ok(complainService.createBookingComplains(complainRequest));
    }

    @PostMapping("/approve-booking-complain/{bookingId}")
    public ResponseEntity<ComplainResponse> approveBookingComplain(@PathVariable Long bookingId) {
        return ResponseEntity.ok(complainService.approveBookingComplains(bookingId));
    }

    @PostMapping("/cancel-booking-complain/{bookingId}")
    @Operation(summary = "cancel complain for booking from user")
    public ResponseEntity<ComplainResponse> cancelBookingComplain(@PathVariable Long bookingId) {
        return ResponseEntity.ok(complainService.cancelBookingComplains(bookingId));
    }

    @PostMapping("/deny-booking-complain/{bookingId}")
    @Operation(summary = "deny booking complain from staff")
    public ResponseEntity<ComplainResponse> denyBookingComplain(@PathVariable Long bookingId) {
        return ResponseEntity.ok(complainService.denyBookingComplains(bookingId));
    }

    @PostMapping("/complete-booking-Complain/{bookingId}")
    @Operation(summary = "complete booking complain from staff")
    public ResponseEntity<ComplainResponse> completeBookingComplain(@PathVariable Long bookingId) {
        return ResponseEntity.ok(complainService.completeBookingComplains(bookingId));
    }

    @GetMapping("/list")
    @Operation(summary = "List complaints for staff with pagination and optional status filter")
    public ResponseEntity<PageResponse<java.util.List<ComplainResponse>>> listComplaints(
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String statusName) {
        return ResponseEntity.ok(complainService.listComplaints(pageNo, pageSize, statusName));
    }
}
