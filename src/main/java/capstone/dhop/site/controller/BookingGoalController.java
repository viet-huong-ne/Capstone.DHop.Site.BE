package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.booking.BookingGoalRequest;
import capstone.dhop.site.dto.response.booking.BookingGoalResponse;
import capstone.dhop.site.model.enums.JobProviderType;
import capstone.dhop.site.service.interfaces.BookingGoalService;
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

/**
 * Controller quản lý BookingGoal (lookup table do nền tảng quản lý).
 *
 * <h3>Quyền truy cập:</h3>
 * <ul>
 *   <li><b>Public:</b> GET /booking-goals/active - Lấy danh sách goals đang active (cho booking form)</li>
 *   <li><b>STAFF/ADMIN:</b> Tất cả các endpoint CRUD khác</li>
 * </ul>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/booking-goals")
@Tag(name = "Booking Goal Controller", description = "API quản lý mục tiêu booking (lookup table do nền tảng quản lý)")
class BookingGoalController {

    private final BookingGoalService bookingGoalService;

    // ==================== PUBLIC APIs (cho booking form) ====================

    @GetMapping("/active")
    @Operation(
            summary = "Lấy danh sách mục tiêu đang active (Public)",
            description =
                    """
            Public API để lấy danh sách các mục tiêu booking đang active.
            Dùng để hiển thị trong form tạo booking.

            **Filter:**
            - `providerType`: DANCER hoặc CHOREOGRAPHER (optional)

            **Example Response:**
            ```json
            [
              {
                "id": 1,
                "name": "WEDDING_PERFORMANCE",
                "description": "Biểu diễn tại tiệc cưới",
                "providerType": "DANCER",
                "isActive": true
              },
              {
                "id": 2,
                "name": "EVENT_CHOREOGRAPHY",
                "description": "Dựng bài cho sự kiện",
                "providerType": "CHOREOGRAPHER",
                "isActive": true
              }
            ]
            ```
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công")
    })
    public ResponseEntity<ResponseData> getActiveGoals(
            @Parameter(description = "Filter theo provider type", example = "DANCER") @RequestParam(required = false)
                    String providerType) {
        JobProviderType type = providerType != null ? JobProviderType.fromCode(providerType) : null;
        List<BookingGoalResponse> goals = bookingGoalService.getActiveGoals(type);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(goals)
                .build());
    }

    // ==================== STAFF/ADMIN APIs ====================

    @GetMapping
    @PreAuthorize("hasRole('STAFF') || hasRole('ADMIN')")
    @Operation(
            summary = "Lấy tất cả mục tiêu (STAFF/ADMIN)",
            description =
                    """
            Lấy tất cả mục tiêu booking (bao gồm cả inactive).

            **Filter:**
            - `providerType`: DANCER hoặc CHOREOGRAPHER (optional)
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền")
    })
    public ResponseEntity<ResponseData> getAllGoals(
            @Parameter(description = "Filter theo provider type", example = "DANCER") @RequestParam(required = false)
                    String providerType) {
        JobProviderType type = providerType != null ? JobProviderType.fromCode(providerType) : null;
        List<BookingGoalResponse> goals = bookingGoalService.getAllGoals(type);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(goals)
                .build());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('STAFF') || hasRole('ADMIN')")
    @Operation(summary = "Lấy mục tiêu theo ID (STAFF/ADMIN)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> getGoalById(
            @Parameter(description = "ID của goal", example = "1") @PathVariable Long id) {
        BookingGoalResponse goal = bookingGoalService.getGoalById(id);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(goal)
                .build());
    }

    @PostMapping
    @PreAuthorize("hasRole('STAFF') || hasRole('ADMIN')")
    @Operation(
            summary = "Tạo mục tiêu mới (STAFF/ADMIN)",
            description =
                    """
            Tạo mục tiêu booking mới.

            **Validation:**
            - `name`: Bắt buộc, unique
            - `providerType`: Bắt buộc, DANCER hoặc CHOREOGRAPHER

            **Example Request:**
            ```json
            {
              "name": "CORPORATE_EVENT",
              "description": "Biểu diễn tại sự kiện công ty",
              "providerType": "DANCER",
              "isActive": true
            }
            ```
            """)
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Tạo thành công"),
        @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Name đã tồn tại"),
        @ApiResponse(responseCode = "403", description = "Không có quyền")
    })
    public ResponseEntity<ResponseData> createGoal(@Valid @RequestBody BookingGoalRequest request) {
        BookingGoalResponse goal = bookingGoalService.createGoal(request);
        return ResponseEntity.status(201)
                .body(ResponseData.builder()
                        .code(201)
                        .message("Tạo mục tiêu thành công")
                        .result(goal)
                        .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('STAFF') || hasRole('ADMIN')")
    @Operation(
            summary = "Cập nhật mục tiêu (STAFF/ADMIN)",
            description = "Cập nhật thông tin mục tiêu booking.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cập nhật thành công"),
        @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> updateGoal(
            @Parameter(description = "ID của goal", example = "1") @PathVariable Long id,
            @Valid @RequestBody BookingGoalRequest request) {
        BookingGoalResponse goal = bookingGoalService.updateGoal(id, request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Cập nhật mục tiêu thành công")
                .result(goal)
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('STAFF') || hasRole('ADMIN')")
    @Operation(
            summary = "Xóa mục tiêu (STAFF/ADMIN)",
            description = "Xóa mục tiêu (soft delete - set isActive = false).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Xóa thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> deleteGoal(
            @Parameter(description = "ID của goal", example = "1") @PathVariable Long id) {
        bookingGoalService.deleteGoal(id);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Đã xóa mục tiêu")
                .result(null)
                .build());
    }

    @PatchMapping("/{id}/toggle-active")
    @PreAuthorize("hasRole('STAFF') || hasRole('ADMIN')")
    @Operation(
            summary = "Bật/tắt trạng thái active (STAFF/ADMIN)",
            description = "Toggle trạng thái active của mục tiêu.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Thành công"),
        @ApiResponse(responseCode = "403", description = "Không có quyền"),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy")
    })
    public ResponseEntity<ResponseData> toggleActive(
            @Parameter(description = "ID của goal", example = "1") @PathVariable Long id) {
        BookingGoalResponse goal = bookingGoalService.toggleActive(id);
        return ResponseEntity.ok(ResponseData.builder()
                .code(200)
                .message("Đã cập nhật trạng thái")
                .result(goal)
                .build());
    }
}

