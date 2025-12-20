package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.danceType.DanceTypeRequest;
import capstone.dhop.site.dto.response.DanceTypeResponse;
import capstone.dhop.site.service.interfaces.DanceTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/dance-types")
@Tag(name = "Dance Type Controller", description = "API quản lý thể loại nhảy")
class DanceTypeController {

    private final DanceTypeService danceTypeService;

    // ==================== PUBLIC APIs ====================

    @GetMapping("/active")
    @Operation(
            summary = "Lấy danh sách thể loại nhảy đang active (Public)",
            description =
                    """
            **Roles:** Public (không cần đăng nhập)

            Lấy danh sách các thể loại nhảy đang active để hiển thị trong form tạo booking/job post.

            **Response:**
            Trả về danh sách `DanceTypeResponse` với các field:
            - `id`: ID thể loại nhảy
            - `type`: Tên thể loại nhảy
            - `description`: Mô tả
            - `status`: Trạng thái (DANCE_TYPE_ACTIVE)
            - `statusDescription`: Mô tả trạng thái
            """)
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Thành công")})
    public ResponseEntity<ResponseData> getActiveDanceTypes() {
        List<DanceTypeResponse> danceTypes = danceTypeService.getActiveDanceTypes();
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(danceTypes)
                .build());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Lấy thể loại nhảy theo ID (Public)",
            description =
                    """
            **Roles:** Public (không cần đăng nhập)

            Lấy thông tin chi tiết một thể loại nhảy theo ID.
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> findById(
            @Parameter(description = "ID của thể loại nhảy", example = "1") @PathVariable Long id) {
        DanceTypeResponse danceType = danceTypeService.getDanceTypeById(id);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(danceType)
                .build());
    }

    // ==================== STAFF/ADMIN APIs ====================

    @GetMapping
    @PreAuthorize("hasRole('STAFF') || hasRole('ADMIN')")
    @Operation(
            summary = "Lấy tất cả thể loại nhảy (STAFF/ADMIN)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Lấy tất cả thể loại nhảy (bao gồm cả inactive).
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền")
    })
    public ResponseEntity<ResponseData> findAll() {
        List<DanceTypeResponse> danceTypes = danceTypeService.getAllDanceType();
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(danceTypes)
                .build());
    }

    @PostMapping
    @PreAuthorize("hasRole('STAFF') || hasRole('ADMIN')")
    @Operation(
            summary = "Tạo thể loại nhảy mới (STAFF/ADMIN)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Tạo thể loại nhảy mới.
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Tạo thành công"),
        @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Type đã tồn tại"),
        @ApiResponse(responseCode = "403", description = "Không có quyền")
    })
    public ResponseEntity<ResponseData> createDanceType(@RequestBody DanceTypeRequest request) {
        DanceTypeResponse response = danceTypeService.createDanceType(request);
        return ResponseEntity.status(201)
                .body(ResponseData.builder()
                        .code(201)
                        .message("Tạo thể loại nhảy thành công")
                        .result(response)
                        .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('STAFF') || hasRole('ADMIN')")
    @Operation(
            summary = "Cập nhật thể loại nhảy (STAFF/ADMIN)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Cập nhật thông tin thể loại nhảy.
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cập nhật thành công"),
        @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> updateDanceType(
            @Parameter(description = "ID của thể loại nhảy", example = "1") @PathVariable long id,
            @RequestBody DanceTypeRequest request) {
        DanceTypeResponse response = danceTypeService.updateDanceType(id, request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Cập nhật thể loại nhảy thành công")
                .result(response)
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('STAFF') || hasRole('ADMIN')")
    @Operation(
            summary = "Vô hiệu hóa thể loại nhảy (STAFF/ADMIN)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Vô hiệu hóa thể loại nhảy (soft delete - set status = DANCE_TYPE_INACTIVE).
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Vô hiệu hóa thành công"),
        @ApiResponse(responseCode = "400", description = "Thể loại nhảy đang được sử dụng"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> deactivateDanceType(
            @Parameter(description = "ID của thể loại nhảy", example = "1") @PathVariable Long id) {
        danceTypeService.deleteDanceType(id);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Đã vô hiệu hóa thể loại nhảy")
                .result(null)
                .build());
    }
}
