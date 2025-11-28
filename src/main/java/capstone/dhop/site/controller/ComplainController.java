package capstone.dhop.site.controller;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.request.complain.*;
import capstone.dhop.site.dto.response.complain.*;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.service.interfaces.ComplainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/complain")
@Tag(name = "Complain Controller")
class ComplainController {
    private final ComplainService complainService;

    @PostMapping("/booking")
    @Operation(summary = "Create complain for booking (for customer, dancer, choreographer)")
    public ResponseEntity<CreateComplainResponse> createBookingComplain(
            @Valid @RequestBody CreateComplainRequest request) {
        return ResponseEntity.ok(complainService.createBookingComplains(request));
    }

    @PutMapping("/{complainId}/approve")
    @Operation(summary = "Approve booking complain (for staff)")
    public ResponseEntity<ApproveComplainResponse> approveBookingComplain(
            @PathVariable Long complainId, @RequestBody(required = false) ApproveComplainRequest request) {
        if (request == null) {
            request = ApproveComplainRequest.builder().complainId(complainId).build();
        } else {
            request = ApproveComplainRequest.builder()
                    .complainId(complainId)
                    .resolutionNote(request.getResolutionNote())
                    .build();
        }
        return ResponseEntity.ok(complainService.approveBookingComplains(request));
    }

    @PutMapping("/{complainId}/deny")
    @Operation(summary = "Deny booking complain (for staff)")
    public ResponseEntity<DenyComplainResponse> denyBookingComplain(
            @PathVariable Long complainId, @RequestBody(required = false) DenyComplainRequest request) {
        if (request == null) {
            request = DenyComplainRequest.builder().complainId(complainId).build();
        } else {
            request = DenyComplainRequest.builder()
                    .complainId(complainId)
                    .resolutionNote(request.getResolutionNote())
                    .build();
        }
        return ResponseEntity.ok(complainService.denyBookingComplains(request));
    }

    @PutMapping("/complete")
    @Operation(summary = "Complete booking complain (for staff)")
    public ResponseEntity<CompleteComplainResponse> completeBookingComplain(
            @Valid @RequestBody CompleteComplainRequest request) {
        return ResponseEntity.ok(complainService.completeBookingComplains(request));
    }

    @PutMapping("/{complainId}/cancel")
    @Operation(summary = "Cancel complain for booking (for customer, dancer, choreographer)")
    public ResponseEntity<CancelComplainResponse> cancelBookingComplain(@PathVariable Long complainId) {
        CancelComplainRequest request =
                CancelComplainRequest.builder().complainId(complainId).build();
        return ResponseEntity.ok(complainService.cancelBookingComplains(request));
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "Get complain by booking ID (for user)")
    public ResponseEntity<GetComplainByBookingResponse> getComplainByBookingId(@PathVariable Long bookingId) {
        return ResponseEntity.ok(complainService.getComplainByBookingId(bookingId));
    }

    @GetMapping("/admin")
    @Operation(summary = "Get all booking complaints for staff with filters")
    public ResponseEntity<PageResponse<List<ListComplainsResponse>>> getAllBookingComplaintsFromUsers(
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String statusName,
            @RequestParam(required = false) Long bookingId,
            @RequestParam(required = false) String fromUserName) {
        return ResponseEntity.ok(complainService.getAllBookingComplaintsFromUsers(
                pageNo, pageSize, statusName, bookingId, fromUserName));
    }

    @GetMapping("/user")
    @Operation(summary = "Get all booking complaints for current user")
    public ResponseEntity<PageResponse<List<ListComplainsResponse>>> getAllBookingComplaintsForUser(
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String statusName) {
        return ResponseEntity.ok(complainService.getAllBookingComplaintsForUser(pageNo, pageSize, statusName));
    }

    @GetMapping("/types")
    @Operation(summary = "Get complain types by role")
    public ResponseEntity<List<ComplainTypeResponse>> getComplainTypes(@RequestParam(required = false) RoleEnum role) {
        return ResponseEntity.ok(complainService.getComplainTypesByRole(role));
    }
}
