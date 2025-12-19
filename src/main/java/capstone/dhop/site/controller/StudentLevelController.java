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
@RequestMapping("/student-levels")
@Tag(name = "Student Level Controller")
class StudentLevelController {
    private final StudentLevelService studentLevelService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @Operation(summary = "Lấy tất cả trình độ học viên (platform-managed)")
    public ResponseEntity<List<StudentLevelResponse>> getAllLevels() {
        return ResponseEntity.ok(studentLevelService.getAllLevels());
    }

    @GetMapping("/active")
    @Operation(summary = "Lấy các trình độ đang active (public)")
    public ResponseEntity<List<StudentLevelResponse>> getActiveLevels() {
        return ResponseEntity.ok(studentLevelService.getActiveLevels());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @Operation(summary = "Tạo trình độ mới (platform-managed)")
    public ResponseEntity<StudentLevelResponse> createLevel(@Valid @RequestBody StudentLevelRequest request) {
        StudentLevelResponse response = studentLevelService.createLevel(request);
        return ResponseEntity.status(201).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @Operation(summary = "Cập nhật trình độ (platform-managed)")
    public ResponseEntity<StudentLevelResponse> updateLevel(
            @PathVariable Long id, @Valid @RequestBody StudentLevelRequest request) {
        StudentLevelResponse response = studentLevelService.updateLevel(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @Operation(summary = "Xóa trình độ (platform-managed)")
    public ResponseEntity<Void> deleteLevel(@PathVariable Long id) {
        studentLevelService.deleteLevel(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/toggle-active")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @Operation(summary = "Bật/tắt trạng thái active của trình độ (platform-managed)")
    public ResponseEntity<Void> toggleActive(@PathVariable Long id) {
        studentLevelService.toggleActive(id);
        return ResponseEntity.ok().build();
    }
}
