package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.choreographer.StudentLevelRequest;
import capstone.dhop.site.dto.response.choreographer.StudentLevelResponse;
import capstone.dhop.site.service.interfaces.StudentLevelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
@Tag(name = "Student Level Controller", description = "API quản lý trình độ học viên")
class StudentLevelController {
    private final StudentLevelService studentLevelService;

    // ==================== PUBLIC APIs ====================

    @GetMapping("/active")
    @Operation(
            summary = "Lấy danh sách trình độ học viên đang active (Public)",
            description =
                    """
            **Roles:** Public (không cần đăng nhập)

            Lấy danh sách các trình độ học viên đang active để hiển thị trong form tạo job post CHOREOGRAPHER.

            **Response:**
            Trả về danh sách `StudentLevelResponse` với các field:
            - `id`: ID trình độ
            - `name`: Tên trình độ
            - `description`: Mô tả
            - `isActive`: Trạng thái active
            """)
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Thành công")})
    public ResponseEntity<ResponseData> getActiveLevels() {
        List<StudentLevelResponse> levels = studentLevelService.getActiveLevels();
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(levels)
                .build());
    }

    // ==================== STAFF/ADMIN APIs ====================

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @Operation(
            summary = "Lấy tất cả trình độ học viên (STAFF/ADMIN)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Lấy tất cả trình độ học viên (bao gồm cả inactive).
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền")
    })
    public ResponseEntity<ResponseData> getAllLevels() {
        List<StudentLevelResponse> levels = studentLevelService.getAllLevels();
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(levels)
                .build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @Operation(
            summary = "Tạo trình độ học viên mới (STAFF/ADMIN)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Tạo trình độ học viên mới.
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Tạo thành công"),
        @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
        @ApiResponse(responseCode = "403", description = "Không có quyền")
    })
    public ResponseEntity<ResponseData> createLevel(@Valid @RequestBody StudentLevelRequest request) {
        StudentLevelResponse response = studentLevelService.createLevel(request);
        return ResponseEntity.status(201)
                .body(ResponseData.builder()
                        .code(201)
                        .message("Tạo trình độ học viên thành công")
                        .result(response)
                        .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @Operation(
            summary = "Cập nhật trình độ học viên (STAFF/ADMIN)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Cập nhật thông tin trình độ học viên.
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cập nhật thành công"),
        @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> updateLevel(
            @Parameter(description = "ID của trình độ", example = "1") @PathVariable Long id,
            @Valid @RequestBody StudentLevelRequest request) {
        StudentLevelResponse response = studentLevelService.updateLevel(id, request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Cập nhật trình độ học viên thành công")
                .result(response)
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @Operation(
            summary = "Xóa trình độ học viên (STAFF/ADMIN)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Xóa trình độ học viên.
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Xóa thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> deleteLevel(
            @Parameter(description = "ID của trình độ", example = "1") @PathVariable Long id) {
        studentLevelService.deleteLevel(id);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Đã xóa trình độ học viên")
                .result(null)
                .build());
    }

    @PatchMapping("/{id}/toggle-active")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @Operation(
            summary = "Bật/tắt trạng thái active của trình độ học viên (STAFF/ADMIN)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Toggle trạng thái active của trình độ học viên.
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> toggleActive(
            @Parameter(description = "ID của trình độ", example = "1") @PathVariable Long id) {
        studentLevelService.toggleActive(id);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Đã cập nhật trạng thái")
                .result(null)
                .build());
    }
}
