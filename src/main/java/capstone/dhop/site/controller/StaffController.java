package capstone.dhop.site.controller;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.staff.StaffRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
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

    @GetMapping("/dancers/pending")
    @Operation(summary = "Get all pending dancers")
    public ResponseEntity<PageResponse<List<DancerResponse>>> getAllPendingApprovalDancers(
            @RequestParam(defaultValue = "1", required = false) int pageNo,
            @Min(10) @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ResponseEntity.ok(staffService.getPendingDancers(pageNo, pageSize, sortBy));
    }

    @GetMapping("/choreographers/pending")
    @Operation(summary = "Get all pending choreographers")
    public ResponseEntity<PageResponse<List<ChoreographerResponse>>> getAllPendingApprovalChoreographers(
            @RequestParam(defaultValue = "1", required = false) int pageNo,
            @Min(10) @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ResponseEntity.ok(staffService.getPendingChoreographers(pageNo, pageSize, sortBy));
    }

    @PutMapping("/dancers/approval")
    @Operation(summary = "Staff approve dancer")
    public ResponseEntity<ResponseData> staffApprovalForDancer(@RequestBody StaffRequest request) {
        return ResponseEntity.ok(staffService.staffApproveDancer(request));
    }

    @PutMapping("/dancers/deny")
    @Operation(summary = "Staff deny dancer")
    public ResponseEntity<ResponseData> staffDenyApprovalForDancer(@RequestBody StaffRequest request) {
        return ResponseEntity.ok(staffService.staffDenyDancer(request));
    }

    @PutMapping("/choreographers/approval")
    @Operation(summary = "Staff approve choreographer")
    public ResponseEntity<ResponseData> staffApprovalForChoreographer(@RequestBody StaffRequest request) {
        return ResponseEntity.ok(staffService.staffApproveChoreographer(request));
    }

    @PutMapping("/choreographers/deny")
    @Operation(summary = "Staff deny choreographer")
    public ResponseEntity<ResponseData> staffDenyApprovalForChoreographer(@RequestBody StaffRequest request) {
        return ResponseEntity.ok(staffService.staffDenyChoreographer(request));
    }

    @GetMapping("/choreographers/performances/{id}")
    @Operation(summary = "Staff view detail performance of choreographer")
    public ResponseEntity<List<PerformanceResponse>> viewPerformanceOfChoreographer(@PathVariable long id) {
        return ResponseEntity.ok(staffService.viewPerformanceOfChoreographer(id));
    }

    @GetMapping("/dancers/performances/{id}")
    @Operation(summary = "Staff view detail performance of dancer")
    public ResponseEntity<List<PerformanceResponse>> viewPerformanceOfDancer(@PathVariable long id) {
        return ResponseEntity.ok(staffService.viewPerformanceOfDancer(id));
    }
}
