package capstone.dhop.site.controller;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.dto.request.notification.notification.NotificationResponse;
import capstone.dhop.site.service.interfaces.NotificationService;
import capstone.dhop.site.service.interfaces.PaginationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notifications")
@Tag(
        name = "Notification Controller",
        description =
                """
        API quản lý notification của user (in-app notification).

        **Các chức năng chính:**
        - Gửi notification thủ công tới một hoặc nhiều user (dùng cho STAFF/ADMIN hoặc internal tool)
        - Lấy danh sách notification theo phân trang cho current user
        - Đếm số notification chưa đọc
        - Đánh dấu 1 notification đã đọc hoặc đánh dấu tất cả đã đọc
        - Xóa 1 notification hoặc xóa toàn bộ notification của current user
        """)
class NotificationController {

    private final NotificationService notificationService;
    private final PaginationService paginationService;

    @PostMapping
    @Operation(
            summary = "Gửi notification tới user cụ thể",
            description =
                    """
            **Roles:** Thường dùng cho ADMIN/STAFF hoặc service nội bộ.

            Gửi một notification tới một hoặc nhiều user dựa trên danh sách user UUID.

            **Request Body (`NotificationRequest`):**
            - `userUuids`: Danh sách UUID của user nhận thông báo
            - `title`: Tiêu đề của notification
            - `body`: Nội dung chi tiết
            - `type`: Loại notification (ví dụ: BOOKING_UPDATE, PAYMENT_SUCCESS, SYSTEM, ...)
            - `data`: JSON kèm metadata (bookingId, redirectScreen, v.v.)

            **Response (`NotificationResponse`):**
            - Thông tin notification đã được tạo / gửi.
            """)
    ResponseEntity<NotificationResponse> createNotifications(@RequestBody NotificationRequest request) {
        return ResponseEntity.status(201).body(notificationService.createNotification(request));
    }

    @GetMapping
    @Operation(
            summary = "Lấy danh sách notification của current user (phân trang)",
            description =
                    """
            **Roles:** USER, DANCER, CHOREOGRAPHER, STAFF, ADMIN

            Lấy danh sách notification gắn với account đang đăng nhập, có phân trang.
            Notification được sắp xếp theo thời gian tạo giảm dần (mới nhất trước).

            **Query Parameters:**
            - `pageNo`: Số trang (bắt đầu từ 1, default: 1)
            - `pageSize`: Số lượng phần tử mỗi trang (default: 20)

            **Response (`PageResponse<List<NotificationResponse>>`):**
            - `content`: Danh sách notification (id, title, body, isRead, createdAt, type, data, ...)
            - `pageNo`, `pageSize`, `totalPages`, `totalElements`
            """)
    ResponseEntity<PageResponse<List<NotificationResponse>>> getNotifications(
            @RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "20") int pageSize) {

        PageResponse<List<NotificationResponse>> response = paginationService.getPaginatedResponse(
                pageNo, pageSize, null, pageable -> notificationService.getNotifications(pageNo, pageSize));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/unread-count")
    @Operation(
            summary = "Đếm số lượng notification chưa đọc",
            description =
                    """
            **Roles:** USER, DANCER, CHOREOGRAPHER, STAFF, ADMIN

            Trả về số lượng notification có trạng thái `unread` của current user.

            **Response (`ResponseData`):**
            - `result`: Số lượng notification chưa đọc (integer).
            """)
    ResponseEntity<ResponseData> getUnreadNotificationCount() {
        return ResponseEntity.ok(notificationService.getUnreadNotificationCount());
    }

    @PatchMapping("/{notificationId}/read")
    @Operation(
            summary = "Đánh dấu 1 notification là đã đọc",
            description =
                    """
            **Roles:** USER, DANCER, CHOREOGRAPHER, STAFF, ADMIN

            Đánh dấu một notification cụ thể là `read`.

            **Path Parameters:**
            - `notificationId`: ID (hoặc UUID) của notification cần đánh dấu đã đọc

            **Kết quả:**
            - Cập nhật trạng thái isRead = true cho notification tương ứng (nếu thuộc về current user).
            """)
    ResponseEntity<Void> markNotificationAsRead(@PathVariable String notificationId) {
        notificationService.markNotificationAsRead(notificationId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/read-all")
    @Operation(
            summary = "Đánh dấu toàn bộ notification là đã đọc",
            description =
                    """
            **Roles:** USER, DANCER, CHOREOGRAPHER, STAFF, ADMIN

            Đánh dấu tất cả notification của current user là `read`.
            """)
    ResponseEntity<Void> markAllNotificationsAsRead() {
        notificationService.markAllNotificationAsRead();
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{notificationId}")
    @Operation(
            summary = "Xóa 1 notification",
            description =
                    """
            **Roles:** USER, DANCER, CHOREOGRAPHER, STAFF, ADMIN

            Xóa vĩnh viễn một notification cụ thể của current user.

            **Path Parameters:**
            - `notificationId`: ID (hoặc UUID) của notification
            """)
    ResponseEntity<Void> deleteNotification(@PathVariable String notificationId) {
        notificationService.deleteNotification(notificationId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(
            summary = "Xóa toàn bộ notification của current user",
            description =
                    """
            **Roles:** USER, DANCER, CHOREOGRAPHER, STAFF, ADMIN

            Xóa tất cả notification của current user (thường là thao tác dọn hộp thư thông báo).
            """)
    ResponseEntity<Void> deleteAllNotifications() {
        notificationService.deleteAllNotification();
        return ResponseEntity.noContent().build();
    }
}
