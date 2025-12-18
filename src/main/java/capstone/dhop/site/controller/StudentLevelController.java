package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.choreographer.StudentLevelRequest;
import capstone.dhop.site.dto.response.choreographer.StudentLevelResponse;
import capstone.dhop.site.service.interfaces.StudentLevelService;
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
@RequestMapping("/choreographer/student-levels")
@Tag(name = "Student Level Controller")
@PreAuthorize("hasRole('CHOREOGRAPHY')")
class StudentLevelController {
    private final StudentLevelService studentLevelService;

    @GetMapping
    @Operation(summary = "Lấy tất cả trình độ học viên của biên đạo")
    public ResponseEntity<List<StudentLevelResponse>> getAllLevels() {
        return ResponseEntity.ok(studentLevelService.getAllLevels());
    }

    @GetMapping("/active")
    @Operation(summary = "Lấy các trình độ đang active")
    public ResponseEntity<List<StudentLevelResponse>> getActiveLevels() {
        return ResponseEntity.ok(studentLevelService.getActiveLevels());
    }

    @PostMapping
    @Operation(summary = "Tạo trình độ mới")
    public ResponseEntity<StudentLevelResponse> createLevel(
            @Valid @RequestBody StudentLevelRequest request) {
        StudentLevelResponse response = studentLevelService.createLevel(request);
        return ResponseEntity.status(201).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật trình độ")
    public ResponseEntity<StudentLevelResponse> updateLevel(
            @PathVariable Long id, @Valid @RequestBody StudentLevelRequest request) {
        StudentLevelResponse response = studentLevelService.updateLevel(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa trình độ")
    public ResponseEntity<Void> deleteLevel(@PathVariable Long id) {
        studentLevelService.deleteLevel(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/toggle-active")
    @Operation(summary = "Bật/tắt trạng thái active của trình độ")
    public ResponseEntity<Void> toggleActive(@PathVariable Long id) {
        studentLevelService.toggleActive(id);
        return ResponseEntity.ok().build();
    }
}

