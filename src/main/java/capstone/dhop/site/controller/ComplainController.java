package capstone.dhop.site.controller;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.request.complain.ApproveComplainRequest;
import capstone.dhop.site.dto.request.complain.CompleteComplainRequest;
import capstone.dhop.site.dto.request.complain.CreateBookingComplainRequest;
import capstone.dhop.site.dto.request.complain.CreateGeneralComplainRequest;
import capstone.dhop.site.dto.request.complain.DenyComplainRequest;
import capstone.dhop.site.dto.response.complain.*;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.service.interfaces.ComplainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/complain")
@Tag(
        name = "Complain Controller",
        description =
                """
        API quản lý khiếu nại (complain) cho các luồng Booking, Subscription hoặc khiếu nại chung hệ thống.

        **Các nhóm chính:**
        - Tạo khiếu nại cho booking (customer / dancer / choreographer)
        - Tạo khiếu nại chung (subscription, vấn đề hệ thống, thanh toán, v.v.)
        - Staff xử lý vòng đời khiếu nại: APPROVE, DENY, COMPLETE
        - User hủy complain của mình, xem danh sách complain của mình
        - Admin/Staff xem danh sách complain toàn hệ thống với filter
        """)
class ComplainController {
    private final ComplainService complainService;

    @PostMapping("/booking")
    @Operation(
            summary = "Tạo khiếu nại cho booking",
            description =
                    """
            **Roles:** USER (Customer), DANCER, CHOREOGRAPHER

            Tạo complain gắn với một booking cụ thể (ví dụ: chất lượng dịch vụ, không đến đúng giờ, tranh chấp thanh toán, ...).

            **Request Body (`CreateBookingComplainRequest`):**
            - `bookingId`: ID của booking cần khiếu nại (bắt buộc)
            - `complainTypeCode`: Mã loại khiếu nại (lấy từ API `/api/complain/types`)
            - `title`: Tiêu đề ngắn gọn của khiếu nại
            - `description`: Mô tả chi tiết nội dung khiếu nại
            - `evidences`: Danh sách link/file chứng cứ (nếu có)

            **Response (`CreateComplainResponse`):**
            - Thông tin complain vừa được tạo (id, code, status, createdAt, ...).

            **Lưu ý:**
            - Mỗi booking có thể có nhiều complain, nhưng BE có thể giới hạn theo rule nghiệp vụ.
            - Sau khi tạo, staff sẽ xem complain trong danh sách để xử lý (approve/deny/complete).
            """)
    public ResponseEntity<CreateComplainResponse> createBookingComplain(
            @Valid @RequestBody CreateBookingComplainRequest request) {
        return ResponseEntity.status(201).body(complainService.createBookingComplains(request));
    }

    @PostMapping
    @Operation(
            summary = "Tạo khiếu nại chung / subscription / hệ thống",
            description =
                    """
            **Roles:** USER (Customer), DANCER, CHOREOGRAPHER

            Tạo complain không gắn trực tiếp với một booking cụ thể, ví dụ:
            - Vấn đề về subscription / gói dịch vụ
            - Vấn đề về hệ thống / thanh toán / support

            **Request Body (`CreateGeneralComplainRequest`):**
            - `complainTypeCode`: Mã loại complain (ví dụ: SUBSCRIPTION_ISSUE, SYSTEM_ERROR, PAYMENT_ISSUE, ...)
            - `title`: Tiêu đề complain
            - `description`: Mô tả chi tiết
            - `evidences`: Danh sách chứng cứ (ảnh, link, ... nếu có)

            **Response (`CreateComplainResponse`):**
            - Thông tin complain vừa được tạo.
            """)
    public ResponseEntity<CreateComplainResponse> createGeneralComplain(
            @Valid @RequestBody CreateGeneralComplainRequest request) {
        return ResponseEntity.status(201).body(complainService.createGeneralComplains(request));
    }

    @PutMapping("/{complainId}/approve")
    @Operation(
            summary = "Approve complain (STAFF)",
            description =
                    """
            **Roles:** STAFF

            Staff duyệt complain sau khi đã kiểm tra thông tin, chứng cứ.

            **Path Parameters:**
            - `complainId`: ID của complain cần approve

            **Request Body (`ApproveComplainRequest`):**
            - `note`: Ghi chú nội bộ / lý do approve (optional)
            - Các field khác (nếu có) tùy vào rule nghiệp vụ.

            **Kết quả:**
            - Cập nhật trạng thái complain sang APPROVED (hoặc tương đương).
            - Có thể trigger các luồng khác: refund, warning user, v.v. (tùy vào implement BE).
            """)
    public ResponseEntity<ApproveComplainResponse> approveBookingComplain(
            @PathVariable Long complainId, @RequestBody ApproveComplainRequest request) {
        return ResponseEntity.ok(complainService.approveBookingComplains(complainId, request));
    }

    @PutMapping("/{complainId}/deny")
    @Operation(
            summary = "Từ chối complain (STAFF)",
            description =
                    """
            **Roles:** STAFF

            Staff từ chối complain nếu không đủ cơ sở hoặc không đúng quy định.

            **Path Parameters:**
            - `complainId`: ID complain cần từ chối

            **Request Body (`DenyComplainRequest`):**
            - `reason`: Lý do từ chối complain (hiển thị cho user)

            **Kết quả:**
            - Complain chuyển sang trạng thái DENIED.
            - User sẽ thấy lý do bị từ chối trong lịch sử complain.
            """)
    public ResponseEntity<DenyComplainResponse> denyBookingComplain(
            @PathVariable Long complainId, @RequestBody DenyComplainRequest request) {
        return ResponseEntity.ok(complainService.denyBookingComplains(complainId, request));
    }

    @PutMapping("/{complainId}/complete")
    @Operation(
            summary = "Hoàn tất xử lý complain (STAFF)",
            description =
                    """
            **Roles:** STAFF

            Đánh dấu complain đã được xử lý xong (đã refund / đã hỗ trợ xong / đã giải quyết tranh chấp).

            **Path Parameters:**
            - `complainId`: ID complain cần complete

            **Request Body (`CompleteComplainRequest`):**
            - `resolution`: Mô tả kết quả xử lý (ví dụ: đã refund X%, đã liên hệ user, ...)

            **Kết quả:**
            - Complain chuyển sang trạng thái COMPLETED.
            - Thường là trạng thái cuối cùng trong vòng đời complain.
            """)
    public ResponseEntity<CompleteComplainResponse> completeBookingComplain(
            @PathVariable Long complainId, @Valid @RequestBody CompleteComplainRequest request) {
        return ResponseEntity.ok(complainService.completeBookingComplains(complainId, request));
    }

    @PutMapping("/{complainId}/cancel")
    @Operation(
            summary = "User hủy complain của mình",
            description =
                    """
            **Roles:** USER (Customer), DANCER, CHOREOGRAPHER

            Hủy complain khi user không muốn tiếp tục xử lý (ví dụ: hai bên đã tự thương lượng được).

            **Path Parameters:**
            - `complainId`: ID complain cần hủy

            **Điều kiện chung (tham khảo):**
            - Chỉ owner của complain mới được hủy.
            - Có thể chỉ cho phép hủy khi complain ở trạng thái PENDING/APPROVED (tùy rule).
            """)
    public ResponseEntity<CancelComplainResponse> cancelComplain(@PathVariable Long complainId) {
        return ResponseEntity.ok(complainService.cancelBookingComplains(complainId));
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(
            summary = "Lấy complain theo Booking ID (User)",
            description =
                    """
            **Roles:** USER (Customer), DANCER, CHOREOGRAPHER, STAFF, ADMIN

            Lấy thông tin complain gắn với một booking cụ thể.

            **Path Parameters:**
            - `bookingId`: ID của booking

            **Response (`GetComplainByBookingResponse`):**
            - Thông tin complain hiện tại (nếu tồn tại).
            """)
    public ResponseEntity<GetComplainByBookingResponse> getComplainByBookingId(@PathVariable Long bookingId) {
        return ResponseEntity.ok(complainService.getComplainByBookingId(bookingId));
    }

    @GetMapping("/admin")
    @Operation(
            summary = "Danh sách complain booking (Admin/Staff) với filter & phân trang",
            description =
                    """
            **Roles:** ADMIN, STAFF

            Lấy danh sách complain liên quan đến booking của tất cả user trong hệ thống, có hỗ trợ filter.

            **Query Parameters:**
            - `pageNo`: Trang hiện tại (default: 0)
            - `pageSize`: Kích thước trang (default: 20)
            - `statusName`: Lọc theo trạng thái complain (PENDING, APPROVED, DENIED, COMPLETED, CANCELLED, ...)
            - `bookingId`: Lọc theo một booking cụ thể
            - `fromUserName`: Lọc theo tên người gửi complain

            **Response (`PageResponse<List<ListComplainsResponse>>`):**
            - `content`: Danh sách complain
            - `pageNo`, `pageSize`, `totalPages`, `totalElements`
            """)
    public ResponseEntity<PageResponse<List<ListComplainsResponse>>> getAllBookingComplaintsFromUsers(
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String statusName,
            @RequestParam(required = false) Long bookingId,
            @RequestParam(required = false) String fromUserName) {
        return ResponseEntity.ok(complainService.getAllBookingComplaintsFromUsers(
                pageNo, pageSize, statusName, bookingId, fromUserName));
    }

    @GetMapping("/user")
    @Operation(
            summary = "Danh sách complain booking của current user",
            description =
                    """
            **Roles:** USER (Customer), DANCER, CHOREOGRAPHER

            Lấy danh sách complain booking mà user hiện tại đã tạo.

            **Query Parameters:**
            - `pageNo`: Trang hiện tại (default: 0)
            - `pageSize`: Kích thước trang (default: 20)
            - `statusName`: Lọc theo trạng thái complain (optional)

            **Response (`PageResponse<List<ListComplainsResponse>>`):**
            - Danh sách complain của chính user đang đăng nhập.
            """)
    public ResponseEntity<PageResponse<List<ListComplainsResponse>>> getAllBookingComplaintsForUser(
            @RequestParam(required = false, defaultValue = "0") Integer pageNo,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String statusName) {
        return ResponseEntity.ok(complainService.getAllBookingComplaintsForUser(pageNo, pageSize, statusName));
    }

    @GetMapping("/types")
    @Operation(
            summary = "Lấy danh sách loại complain theo role",
            description =
                    """
            **Roles:** Public / Tất cả

            Trả về danh sách các loại complain mà từng loại role có thể dùng.

            **Query Parameters:**
            - `role` (optional): `USER`, `DANCER`, `CHOREOGRAPHER`, `STAFF`, `ADMIN`
              - Nếu không truyền → trả về tất cả loại complain cho mọi role.

            **Response (`List<ComplainTypeResponse>`):**
            - Mỗi phần tử chứa thông tin: code, name, description, role áp dụng, ...
            """)
    public ResponseEntity<List<ComplainTypeResponse>> getComplainTypes(@RequestParam(required = false) RoleEnum role) {
        return ResponseEntity.ok(complainService.getComplainTypesByRole(role));
    }
}
