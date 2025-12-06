package capstone.dhop.site.controller;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.request.complain.ApproveComplainRequest;
import capstone.dhop.site.dto.request.complain.CompleteComplainRequest;
import capstone.dhop.site.dto.request.complain.CreateBookingComplainRequest;
import capstone.dhop.site.dto.request.complain.CreateGeneralComplainRequest;
import capstone.dhop.site.dto.request.complain.DenyComplainRequest;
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
            @Valid @RequestBody CreateBookingComplainRequest request) {
        return ResponseEntity.status(201).body(complainService.createBookingComplains(request));
    }

    @PostMapping
    @Operation(summary = "Create complain for subscription or general system issues")
    public ResponseEntity<CreateComplainResponse> createGeneralComplain(
            @Valid @RequestBody CreateGeneralComplainRequest request) {
        return ResponseEntity.status(201).body(complainService.createGeneralComplains(request));
    }

    @PutMapping("/{complainId}/approve")
    @Operation(summary = "Approve booking complain (for staff)")
    public ResponseEntity<ApproveComplainResponse> approveBookingComplain(
            @PathVariable Long complainId, @RequestBody ApproveComplainRequest request) {
        return ResponseEntity.ok(complainService.approveBookingComplains(complainId, request));
    }

    @PutMapping("/{complainId}/deny")
    @Operation(summary = "Deny booking complain (for staff)")
    public ResponseEntity<DenyComplainResponse> denyBookingComplain(
            @PathVariable Long complainId, @RequestBody DenyComplainRequest request) {
        return ResponseEntity.ok(complainService.denyBookingComplains(complainId, request));
    }

    @PutMapping("/{complainId}/complete")
    @Operation(summary = "Complete booking complain (for staff)")
    public ResponseEntity<CompleteComplainResponse> completeBookingComplain(
            @PathVariable Long complainId, @Valid @RequestBody CompleteComplainRequest request) {
        return ResponseEntity.ok(complainService.completeBookingComplains(complainId, request));
    }

    @PutMapping("/{complainId}/cancel")
    @Operation(summary = "Cancel complain (for customer, dancer, choreographer)")
    public ResponseEntity<CancelComplainResponse> cancelComplain(@PathVariable Long complainId) {
        return ResponseEntity.ok(complainService.cancelBookingComplains(complainId));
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
