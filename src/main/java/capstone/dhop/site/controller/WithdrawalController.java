package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.withdrawal.WithdrawalNoteRequest;
import capstone.dhop.site.dto.request.withdrawal.WithdrawalRequest;
import capstone.dhop.site.dto.response.withdrawal.WithdrawalResponse;
import capstone.dhop.site.service.interfaces.WithdrawalService;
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
@RequestMapping("/withdrawals")
@Tag(name = "Withdrawal Controller")
class WithdrawalController {

    private final WithdrawalService withdrawalService;

    @PostMapping
    @PreAuthorize("hasRole('DANCER') || hasRole('CHOREOGRAPHY')")
    @Operation(summary = "Submit withdrawal request, only work for DANCER AND CHOREOGRAPHER")
    ResponseEntity<ResponseData> submitWithdrawalRequest(@Valid @RequestBody WithdrawalRequest request) {
        return ResponseEntity.status(201).body(withdrawalService.submitWithdrawalRequest(request));
    }

    @GetMapping
    @Operation(summary = "Get all withdrawals request")
    ResponseEntity<List<WithdrawalResponse>> getAllWithdrawals() {
        return ResponseEntity.ok(withdrawalService.getAllPendingWithdrawals());
    }

    @PatchMapping("/approve/{id}")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(summary = "Approve withdrawal")
    ResponseEntity<WithdrawalResponse> approveWithdrawal(@PathVariable Long id) {
        return ResponseEntity.ok(withdrawalService.approveWithdrawal(id));
    }

    @PatchMapping("/deny/{id}")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(summary = "deny withdrawal")
    ResponseEntity<WithdrawalResponse> denyWithdrawal(
            @PathVariable Long id, @RequestBody @Valid WithdrawalNoteRequest request) {
        return ResponseEntity.ok(withdrawalService.denyWithdrawal(id, request));
    }

    @GetMapping("/list")
    @Operation(summary = "Get current user withdrawal list")
    ResponseEntity<List<WithdrawalResponse>> getCurrentWithdrawals() {
        return ResponseEntity.ok(withdrawalService.getCurrentUserWithdrawal());
    }
}
