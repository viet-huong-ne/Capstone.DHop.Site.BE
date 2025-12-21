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

/**
 * Controller quản lý Student Level (Trình độ học viên).
 *
 * <h3>Mục đích:</h3>
 * <p>
 * Cung cấp các API để quản lý danh sách trình độ học viên trong hệ thống:
 * </p>
 * <ul>
 *   <li><b>Public API:</b> Lấy danh sách trình độ đang active để hiển thị trong form tạo job post</li>
 *   <li><b>Admin/Staff API:</b> Quản lý đầy đủ (CRUD) các trình độ học viên</li>
 * </ul>
 *
 * <h3>Luồng sử dụng:</h3>
 * <ol>
 *   <li>Customer tạo job post CHOREOGRAPHER → Chọn studentLevelId từ danh sách active</li>
 *   <li>Staff/Admin quản lý danh sách trình độ (tạo, cập nhật, xóa, toggle active)</li>
 *   <li>Chỉ các trình độ active mới hiển thị cho customer khi tạo job post</li>
 * </ol>
 *
 * <h3>Lưu ý:</h3>
 * <ul>
 *   <li>Trình độ inactive không hiển thị trong form tạo job post nhưng vẫn tồn tại trong database</li>
 *   <li>Không thể xóa trình độ đang được sử dụng trong các booking/job post</li>
 * </ul>
 */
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
            Trả về danh sách `StudentLevelResponse` (không phân trang) với mỗi item chứa:
            - `id`: ID trình độ (dùng để gửi trong request tạo job post)
            - `name`: Tên trình độ (ví dụ: "Beginner", "Intermediate", "Advanced")
            - `description`: Mô tả chi tiết về trình độ
            - `isActive`: Trạng thái active (luôn là true trong response này)

            **Mục đích:**
            - Hiển thị dropdown/select trong form tạo job post CHOREOGRAPHER
            - Customer chọn trình độ học viên phù hợp với nhu cầu
            - Chỉ hiển thị các trình độ đang active (không hiển thị inactive)

            **Ví dụ sử dụng:**
            - GET /student-levels/active
            - Response: [{"id": 1, "name": "Beginner", "description": "Người mới bắt đầu", "isActive": true}, ...]

            **Lưu ý:**
            - Danh sách được sắp xếp theo thứ tự tạo hoặc thứ tự định nghĩa
            - Nếu không có trình độ nào active, trả về danh sách rỗng []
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

            Staff/Admin xem tất cả trình độ học viên trong hệ thống, bao gồm cả các trình độ đang inactive.

            **Response:**
            Trả về danh sách `StudentLevelResponse` (không phân trang) với:
            - Tất cả các field như `/active`
            - `isActive`: Có thể là true hoặc false

            **Mục đích:**
            - Quản lý danh sách trình độ đầy đủ
            - Xem các trình độ đã bị vô hiệu hóa
            - Phục vụ cho việc quản lý và cập nhật

            **Lưu ý:**
            - Chỉ Staff và Admin mới có quyền truy cập
            - Bao gồm cả các trình độ inactive để có thể quản lý và kích hoạt lại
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

            Staff/Admin tạo trình độ học viên mới trong hệ thống.

            **Request Body:**
            Gửi `StudentLevelRequest` với:
            - `name`: Tên trình độ (bắt buộc, ví dụ: "Beginner", "Intermediate", "Advanced")
            - `description`: Mô tả chi tiết về trình độ (optional)

            **Response:**
            Trả về `ResponseData` với:
            - `code`: 201 (Created)
            - `message`: "Tạo trình độ học viên thành công"
            - `result`: `StudentLevelResponse` với thông tin trình độ vừa tạo

            **Mặc định:**
            - Trình độ mới tạo sẽ có `isActive = true` (có thể được sử dụng ngay)

            **Mục đích:**
            - Thêm trình độ mới vào hệ thống
            - Mở rộng danh sách lựa chọn cho customer khi tạo job post
            - Phân loại học viên theo trình độ

            **Lưu ý:**
            - Tên trình độ nên unique để tránh nhầm lẫn
            - Sau khi tạo, trình độ sẽ xuất hiện trong danh sách active ngay lập tức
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

            Staff/Admin cập nhật thông tin của một trình độ học viên.

            **Path Parameters:**
            - `id`: ID của trình độ cần cập nhật (bắt buộc)

            **Request Body:**
            Gửi `StudentLevelRequest` với các field muốn cập nhật:
            - `name`: Tên trình độ mới
            - `description`: Mô tả mới

            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: "Cập nhật trình độ học viên thành công"
            - `result`: `StudentLevelResponse` với thông tin đã cập nhật

            **Lưu ý:**
            - Tất cả các field trong request body sẽ được cập nhật
            - Nếu không gửi field nào, field đó sẽ giữ nguyên giá trị cũ
            - Việc cập nhật không ảnh hưởng đến các job post/booking đã sử dụng trình độ này

            **Error Responses:**
            - `404 NOT_FOUND`: Không tìm thấy trình độ với ID được cung cấp
            - `400 BAD_REQUEST`: Dữ liệu không hợp lệ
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

            Staff/Admin xóa trình độ học viên khỏi hệ thống.

            **Path Parameters:**
            - `id`: ID của trình độ cần xóa (bắt buộc)

            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: "Đã xóa trình độ học viên"
            - `result`: null

            **Lưu ý:**
            - Không thể xóa trình độ đang được sử dụng trong các booking/job post
            - Nếu trình độ đang được sử dụng, nên toggle inactive thay vì xóa
            - Hành động này không thể hoàn tác (permanent delete)

            **Error Responses:**
            - `404 NOT_FOUND`: Không tìm thấy trình độ
            - `400 BAD_REQUEST`: Không thể xóa vì đang được sử dụng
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

            Staff/Admin bật/tắt trạng thái active của trình độ học viên.

            **Path Parameters:**
            - `id`: ID của trình độ cần toggle (bắt buộc)

            **Hành động:**
            - Nếu `isActive = true` → Chuyển sang `false` (ẩn khỏi danh sách active)
            - Nếu `isActive = false` → Chuyển sang `true` (hiển thị trong danh sách active)

            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: "Đã cập nhật trạng thái"
            - `result`: null

            **Mục đích:**
            - Ẩn trình độ không còn phù hợp mà không xóa khỏi database
            - Kích hoạt lại trình độ đã bị vô hiệu hóa
            - Quản lý danh sách trình độ hiển thị cho customer

            **Lưu ý:**
            - Khi inactive, trình độ không hiển thị trong `/active` nhưng vẫn tồn tại trong database
            - Các job post/booking đã sử dụng trình độ này không bị ảnh hưởng
            - Có thể toggle lại bất cứ lúc nào

            **Error Responses:**
            - `404 NOT_FOUND`: Không tìm thấy trình độ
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
