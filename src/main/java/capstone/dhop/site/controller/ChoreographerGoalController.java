package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.choreographer.ChoreographerGoalRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographerGoalResponse;
import capstone.dhop.site.service.interfaces.ChoreographerGoalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/choreographer/goals")
@Tag(name = "Choreographer Goal Controller")
@PreAuthorize("hasRole('CHOREOGRAPHY')")
class ChoreographerGoalController {
    private final ChoreographerGoalService choreographerGoalService;

    @GetMapping
    @Operation(summary = "Lấy tất cả mục tiêu của biên đạo")
    public ResponseEntity<List<ChoreographerGoalResponse>> getAllGoals() {
        return ResponseEntity.ok(choreographerGoalService.getAllGoals());
    }

    @GetMapping("/active")
    @Operation(summary = "Lấy các mục tiêu đang active")
    public ResponseEntity<List<ChoreographerGoalResponse>> getActiveGoals() {
        return ResponseEntity.ok(choreographerGoalService.getActiveGoals());
    }

    @PostMapping
    @Operation(summary = "Tạo mục tiêu mới")
    public ResponseEntity<ChoreographerGoalResponse> createGoal(
            @Valid @RequestBody ChoreographerGoalRequest request) {
        ChoreographerGoalResponse response = choreographerGoalService.createGoal(request);
        return ResponseEntity.status(201).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật mục tiêu")
    public ResponseEntity<ChoreographerGoalResponse> updateGoal(
            @PathVariable Long id, @Valid @RequestBody ChoreographerGoalRequest request) {
        ChoreographerGoalResponse response = choreographerGoalService.updateGoal(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa mục tiêu")
    public ResponseEntity<Void> deleteGoal(@PathVariable Long id) {
        choreographerGoalService.deleteGoal(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/toggle-active")
    @Operation(summary = "Bật/tắt trạng thái active của mục tiêu")
    public ResponseEntity<Void> toggleActive(@PathVariable Long id) {
        choreographerGoalService.toggleActive(id);
        return ResponseEntity.ok().build();
    }
}

