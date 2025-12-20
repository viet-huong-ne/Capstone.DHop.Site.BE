package capstone.dhop.site.controller;

import static org.springframework.http.ResponseEntity.ok;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.staff.ApprovalAction;
import capstone.dhop.site.dto.response.chat.ChatMessageResponse;
import capstone.dhop.site.dto.response.chat.ComplainConversationResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import capstone.dhop.site.service.interfaces.StaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/staff")
@Slf4j(topic = "Staff Controller")
@Tag(name = "Staff Controller")
class StaffController {

    private final StaffService staffService;

    @GetMapping("/dancers/pending")
    @Operation(summary = "Get all pending dancers")
    ResponseEntity<PageResponse<List<DancerResponse>>> getAllPendingApprovalDancers(
            @RequestParam(defaultValue = "1", required = false) int pageNo,
            @Min(10) @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ok(staffService.getPendingDancers(pageNo, pageSize, sortBy));
    }

    @GetMapping("/choreographers/pending")
    @Operation(summary = "Get all pending choreographers")
    ResponseEntity<PageResponse<List<ChoreographerResponse>>> getAllPendingApprovalChoreographers(
            @RequestParam(defaultValue = "1", required = false) int pageNo,
            @Min(10) @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ok(staffService.getPendingChoreographers(pageNo, pageSize, sortBy));
    }

    @PutMapping("/dancers/{id}/approval")
    ResponseEntity<ResponseData> processApprovalDancer(@PathVariable Long id, @RequestParam ApprovalAction action) {
        return ok(staffService.processApprovalDancer(id, action));
    }

    @PutMapping("/choreographer/{id}/approval")
    ResponseEntity<ResponseData> processApprovalChoreographer(
            @PathVariable Long id, @RequestParam ApprovalAction action) {
        return ok(staffService.processApprovalChoreographer(id, action));
    }

    @GetMapping("/choreographers/performances/{id}")
    @Operation(summary = "Staff view detail performance of choreographer")
    ResponseEntity<List<PerformanceResponse>> viewPerformanceOfChoreographer(@PathVariable long id) {
        return ok(staffService.viewPerformanceOfChoreographer(id));
    }

    @GetMapping("/dancers/performances/{id}")
    @Operation(summary = "Staff view detail performance of dancer")
    ResponseEntity<List<PerformanceResponse>> viewPerformanceOfDancer(@PathVariable long id) {
        return ok(staffService.viewPerformanceOfDancer(id));
    }

    @GetMapping("/report")
    ResponseEntity<List<ChatMessageResponse>> getReport() {
        return ok(staffService.getAllReportConversation());
    }

    @GetMapping("/complain-conversations")
    @Operation(summary = "Staff view complain conversation")
    ResponseEntity<ComplainConversationResponse> getComplainConversation(
            @RequestParam long user1, @RequestParam long user2) {
        return ok(staffService.getComplainChat(user1, user2));
    }
}
