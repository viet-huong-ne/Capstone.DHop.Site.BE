package capstone.dhop.site.controller;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.staff.StaffApprovalRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.service.interfaces.StaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/staff")
@Slf4j(topic = "Staff Controller")
@Tag(name = "Staff Controller")
public class StaffController {

    private final StaffService staffService;

    @GetMapping("/dancer")
    @Operation(summary = "Get pending approval dancer")
    public ResponseEntity<PageResponse<List<DancerResponse>>> getAllPendingApprovalDancers(
            @RequestParam(defaultValue = "1", required = false) int pageNo,
            @Min(10) @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ResponseEntity.ok(staffService.getAllPendingApprovalsDancers(pageNo, pageSize, sortBy));
    }

    @GetMapping("/choreographer")
    @Operation(summary = "Get pending approval choreographer")
    public ResponseEntity<PageResponse<List<ChoreographerResponse>>> getAllPendingApprovalChoreographers(
            @RequestParam(defaultValue = "1", required = false) int pageNo,
            @Min(10) @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ResponseEntity.ok(staffService.getAllPendingApprovalsChoreographers(pageNo, pageSize, sortBy));
    }

    @PutMapping("/dancer-approval")
    @Operation(summary = "API for STAFF to APPROVE DANCER")
    public ResponseEntity<ResponseData> staffApprovalForDancer(@RequestBody StaffApprovalRequest request) {
        return ResponseEntity.ok(staffService.staffApproveDancer(request));
    }

    @PutMapping("/dancer-deny")
    @Operation(summary = "API for STAFF to DENY APPROVAL DANCER")
    public ResponseEntity<ResponseData> staffDenyApprovalForDancer(@RequestBody StaffApprovalRequest request) {
        return ResponseEntity.ok(staffService.staffDenyDancer(request));
    }

    @PutMapping("/choreographer-approval")
    @Operation(summary = "API for STAFF to APPROVE")
    public ResponseEntity<ResponseData> staffApprovalForChoreographer(@RequestBody StaffApprovalRequest request) {
        return ResponseEntity.ok(staffService.staffApproveChoreographer(request));
    }

    @PutMapping("/choreographer-deny")
    @Operation(summary = "API for STAFF to DENY APPROVE CHOREOGRAPHER")
    public ResponseEntity<ResponseData> staffDenyApprovalForChoreographer(@RequestBody StaffApprovalRequest request) {
        return ResponseEntity.ok(staffService.staffDenyChoreographer(request));
    }
}
