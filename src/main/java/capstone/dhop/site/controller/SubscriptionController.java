package capstone.dhop.site.controller;

import static org.springframework.http.ResponseEntity.noContent;
import static org.springframework.http.ResponseEntity.ok;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.subscription.SubscriptionPermissionRequest;
import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.BookingLimitResponse;
import capstone.dhop.site.dto.response.subscription.BoostedPerformerResponse;
import capstone.dhop.site.dto.response.subscription.StaffUserSubscriptionResponse;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.dto.response.user.UserSubscriptionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.SubscriptionMapper;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.BookingLimitService;
import capstone.dhop.site.service.interfaces.SubscriptionService;
import capstone.dhop.site.service.interfaces.UserSubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller quản lý Subscription (Gói đăng ký).
 *
 * <h3>Mục đích:</h3>
 * <p>
 * Cung cấp các API để quản lý gói đăng ký và quyền lợi của Provider:
 * </p>
 * <ul>
 *   <li><b>Public API:</b> Xem danh sách gói đăng ký, mua gói, xem thông tin gói của mình</li>
 *   <li><b>Staff API:</b> Quản lý gói đăng ký (CRUD), quản lý permissions, xem danh sách user đã mua</li>
 * </ul>
 *
 * <h3>Luồng mua gói:</h3>
 * <ol>
 *   <li>Provider xem danh sách gói đăng ký</li>
 *   <li>Chọn gói phù hợp → Gọi API mua gói</li>
 *   <li>Thanh toán qua payment gateway</li>
 *   <li>Gói được kích hoạt → Provider có quyền lợi tương ứng</li>
 * </ol>
 *
 * <h3>Các loại gói:</h3>
 * <ul>
 *   <li><b>VIP Membership:</b> Gói thành viên VIP với các quyền lợi đặc biệt</li>
 *   <li><b>Boost:</b> Gói đẩy tin để hiển thị nổi bật trên homepage</li>
 *   <li><b>Statistics:</b> Quyền xem thống kê và dashboard</li>
 * </ul>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/subscription")
@Tag(name = "Subscription Controller", description = "API quản lý gói đăng ký và quyền lợi")
class SubscriptionController {
    private final SubscriptionService subscriptionService;
    private final UserSubscriptionService userSubscriptionService;
    private final BookingLimitService bookingLimitService;
    private final AuthService authService;

    @GetMapping
    @Operation(
            summary = "Lấy danh sách tất cả gói đăng ký (Public)",
            description =
                    """
            **Roles:** Public (Không cần đăng nhập)

            Lấy danh sách tất cả các gói đăng ký đang có trong hệ thống để Provider xem và chọn mua.

            **Response:**
            Trả về danh sách `SubscriptionResponse` (không phân trang) với mỗi item chứa:
            - `id`: ID của gói đăng ký
            - `name`: Tên gói (ví dụ: "VIP Membership", "Boost Package")
            - `description`: Mô tả về gói
            - `price`: Giá gói (VND)
            - `duration`: Thời hạn gói (ngày)
            - `permissions`: Danh sách quyền lợi của gói
            - `isActive`: Trạng thái active

            **Mục đích:**
            - Provider xem các gói đăng ký có sẵn
            - So sánh giá và quyền lợi giữa các gói
            - Chọn gói phù hợp với nhu cầu

            **Lưu ý:**
            - Chỉ hiển thị các gói đang active
            - Provider có thể mua nhiều gói cùng lúc
            """)
    ResponseEntity<List<SubscriptionResponse>> getAllSubscription() {
        return ok(subscriptionService.getAllSubscriptions());
    }

    @PostMapping
    @Operation(
            summary = "Tạo gói đăng ký mới (STAFF)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Staff tạo gói đăng ký mới trong hệ thống.

            **Request Body:**
            Gửi `SubscriptionRequest` với:
            - `name`: Tên gói đăng ký (bắt buộc)
            - `description`: Mô tả về gói
            - `price`: Giá gói (VND, bắt buộc)
            - `duration`: Thời hạn gói (ngày, bắt buộc)
            - `permissions`: Danh sách quyền lợi (permissions) của gói

            **Response:**
            Trả về `SubscriptionResponse` với:
            - `code`: 201 (Created)
            - Thông tin gói đăng ký vừa tạo

            **Mục đích:**
            - Tạo gói đăng ký mới để bán cho Provider
            - Định nghĩa quyền lợi và giá cả

            **Lưu ý:**
            - Gói mới tạo sẽ có `isActive = true` mặc định
            - Cần định nghĩa rõ ràng permissions để Provider hiểu quyền lợi
            """)
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<SubscriptionResponse> addSubscription(
            @Valid @RequestBody SubscriptionRequest subscriptionRequest) {
        return ResponseEntity.status(201).body(subscriptionService.createSubscription(subscriptionRequest));
    }

    @PatchMapping("/{id}")
    @Operation(
            summary = "Cập nhật gói đăng ký (STAFF)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Staff cập nhật thông tin của một gói đăng ký.

            **Path Parameters:**
            - `id`: ID của gói đăng ký cần cập nhật

            **Request Body:**
            Gửi `SubscriptionRequest` với các field muốn cập nhật

            **Response:**
            Trả về `SubscriptionResponse` với thông tin đã cập nhật

            **Lưu ý:**
            - Việc cập nhật không ảnh hưởng đến các user đã mua gói trước đó
            - Chỉ ảnh hưởng đến các user mua gói sau khi cập nhật
            """)
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<SubscriptionResponse> updateSubscription(
            @PathVariable Long id, @Valid @RequestBody SubscriptionRequest request) {
        return ok(subscriptionService.updateSubscription(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Xóa gói đăng ký (STAFF)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Staff "xóa" (ngừng bán) một gói đăng ký khỏi hệ thống.

            **Path Parameters:**
            - `id`: ID của gói đăng ký cần xóa

            **Response:**
            - `204 No Content` nếu xóa thành công

            **Lưu ý:**
            - Hành động này thực chất là: set `status = SUBSCRIPTION_INACTIVE` cho gói
            - Các user đã mua gói này vẫn tiếp tục sử dụng quyền lợi cho tới khi hết hạn (permissions không bị xóa)
            - Gói INACTIVE sẽ:
              - Không hiển thị trong API public `/subscription` (vì chỉ trả về gói ACTIVE)
              - Không thể mua mới qua API `/subscription/buy/{id}` (server sẽ trả lỗi SUBSCRIPTION_NOT_FOUND)
            - Dùng khi muốn ngừng bán gói nhưng không làm mất quyền của user đã mua trước đó
            """)
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<Void> deleteSubscription(@PathVariable Long id) {
        subscriptionService.deleteSubscription(id);
        return noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Lấy chi tiết gói đăng ký theo ID",
            description =
                    """
            **Roles:** Public (Không cần đăng nhập)

            Lấy thông tin chi tiết của một gói đăng ký cụ thể.

            **Path Parameters:**
            - `id`: ID của gói đăng ký

            **Response:**
            Trả về `SubscriptionResponse` với đầy đủ thông tin gói đăng ký

            **Mục đích:**
            - Xem chi tiết gói trước khi quyết định mua
            - Hiển thị trên trang chi tiết gói
            """)
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable Long id) {
        return ok(subscriptionService
                .getSubscription(id)
                .map(SubscriptionMapper::build)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND)));
    }

    @PatchMapping("/{id}/permissions")
    @Operation(
            summary = "Thêm quyền lợi cho gói đăng ký (STAFF)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Staff thêm quyền lợi (permissions) vào một gói đăng ký đã tồn tại.

            **Path Parameters:**
            - `id`: ID của gói đăng ký

            **Request Body:**
            Gửi Set<SubscriptionPermissionRequest> với danh sách permissions muốn thêm

            **Response:**
            Trả về `SubscriptionResponse` với danh sách permissions đã được cập nhật

            **Lưu ý:**
            - Permissions được thêm vào danh sách hiện có (không thay thế)
            - User đã mua gói sẽ tự động có thêm quyền mới
            """)
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<SubscriptionResponse> addPermissions(
            @PathVariable Long id, @RequestBody Set<SubscriptionPermissionRequest> permissions) {
        return ok(subscriptionService.addPermissionToExistSubscription(id, permissions));
    }

    @DeleteMapping("/{id}/permissions/{permission}")
    @Operation(
            summary = "Xóa quyền lợi khỏi gói đăng ký (STAFF)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Staff xóa một quyền lợi cụ thể khỏi gói đăng ký.

            **Path Parameters:**
            - `id`: ID của gói đăng ký
            - `permission`: Tên quyền cần xóa (ví dụ: "VIEW_STATISTICS")

            **Response:**
            Trả về `SubscriptionResponse` với danh sách permissions đã được cập nhật

            **Lưu ý:**
            - User đã mua gói sẽ mất quyền này sau khi xóa
            - Cần cân nhắc kỹ trước khi xóa permission
            """)
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<SubscriptionResponse> removePermission(
            @PathVariable Long id, @PathVariable String permission) {
        return ok(subscriptionService.removePermissionToExistsSubscription(id, permission));
    }

    @PostMapping("/buy/{id}")
    @Operation(
            summary = "Mua gói đăng ký",
            description =
                    """
            **Roles:** USER đã đăng nhập (DANCER hoặc CHOREOGRAPHER)

            Provider mua một gói đăng ký để có quyền lợi tương ứng.

            **Path Parameters:**
            - `id`: ID của gói đăng ký muốn mua

            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: Thông báo
            - `result`: Thông tin checkout URL hoặc payment link

            **Luồng sau khi mua:**
            1. User được redirect đến trang thanh toán
            2. Thanh toán thành công → Gói được kích hoạt
            3. User có quyền lợi tương ứng với gói đã mua

            **Lưu ý:**
            - Chỉ có thể mua các gói đang ở trạng thái `SUBSCRIPTION_ACTIVE`
              - Nếu gói đã bị ngừng bán (`SUBSCRIPTION_INACTIVE`), API sẽ trả lỗi SUBSCRIPTION_NOT_FOUND
              - Điều này đảm bảo user mới không thể mua gói cũ đã ngừng bán, nhưng user cũ vẫn giữ quyền lợi tới khi hết hạn
            - Cần thanh toán để kích hoạt gói
            - Có thể mua nhiều gói cùng lúc (ví dụ: 1 gói VIP + nhiều gói Boost)
            - Gói có thời hạn, hết hạn cần gia hạn hoặc mua lại
            """)
    public ResponseEntity<ResponseData> buySubscription(@PathVariable Long id) {
        return ok(userSubscriptionService.checkoutUrlForSubscription(id));
    }

    @GetMapping("/info")
    @Operation(
            summary = "Lấy thông tin gói đăng ký của user hiện tại",
            description =
                    """
            **Roles:** USER đã đăng nhập

            User xem thông tin các gói đăng ký mà mình đã mua và đang sử dụng.

            **Response:**
            Trả về Set<UserSubscriptionResponse> với:
            - Danh sách các gói đang active
            - Thông tin từng gói: tên, quyền lợi, ngày hết hạn, trạng thái

            **Mục đích:**
            - User xem các gói đang sử dụng
            - Kiểm tra quyền lợi hiện có
            - Xem ngày hết hạn để gia hạn

            **Lưu ý:**
            - Chỉ trả về các gói đang active
            - Gói hết hạn sẽ không hiển thị
            """)
    ResponseEntity<Set<UserSubscriptionResponse>> getSubscriptionInfo() {
        return ok(userSubscriptionService.getCurrentUserSubscription());
    }

    @GetMapping("/staff/vip")
    @Operation(
            summary = "Lấy danh sách user đã mua gói VIP (STAFF)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Staff xem danh sách các Provider (DANCER/CHOREOGRAPHER) đã mua gói VIP Membership.

            **Query Parameters:**
            - `pageNo`: Số trang (mặc định: 1)
            - `pageSize`: Số items mỗi trang (mặc định: 20)
            - `role`: Filter theo role (optional) - `DANCER` hoặc `CHOREOGRAPHER`
            - `sortBy`: Sort field và direction (optional)

            **Response:**
            Trả về `PageResponse` với danh sách `StaffUserSubscriptionResponse` và pagination

            **Mục đích:**
            - Quản lý danh sách VIP members
            - Theo dõi user đã mua gói VIP
            - Phân tích và báo cáo
            """)
    @PreAuthorize("hasRole('STAFF')")
    ResponseEntity<PageResponse<List<StaffUserSubscriptionResponse>>> getVipSubscribers(
            @RequestParam(defaultValue = "1", required = false) int pageNo,
            @RequestParam(defaultValue = "20", required = false) int pageSize,
            @RequestParam(required = false) RoleEnum role,
            @RequestParam(required = false) String sortBy) {
        return ok(subscriptionService.getVipMembershipSubscribers(pageNo, pageSize, role, sortBy));
    }

    @GetMapping("/staff/boost")
    @Operation(
            summary = "Lấy danh sách user đã mua gói Boost (STAFF)",
            description =
                    """
            **Roles:** STAFF, ADMIN

            Staff xem danh sách các Provider đã mua gói Boost (đẩy tin).

            **Query Parameters:** Tương tự như `/staff/vip`

            **Response:** Tương tự như `/staff/vip`

            **Mục đích:**
            - Quản lý danh sách user đã mua gói Boost
            - Theo dõi hiệu quả của gói Boost
            """)
    @PreAuthorize("hasRole('STAFF')")
    ResponseEntity<PageResponse<List<StaffUserSubscriptionResponse>>> getBoostSubscribers(
            @RequestParam(defaultValue = "1", required = false) int pageNo,
            @RequestParam(defaultValue = "20", required = false) int pageSize,
            @RequestParam(required = false) RoleEnum role,
            @RequestParam(required = false) String sortBy) {
        return ok(subscriptionService.getBoostSubscribers(pageNo, pageSize, role, sortBy));
    }

    @GetMapping("/boost/highlight")
    @Operation(
            summary = "Lấy danh sách performer đang mua gói Boost để hiển thị nổi bật (Public)",
            description =
                    """
            **Roles:** Public (Không cần đăng nhập)

            Lấy danh sách các Provider đang mua gói Boost để hiển thị nổi bật trên homepage.

            **Query Parameters:**
            - `role`: Filter theo role (optional) - `DANCER` hoặc `CHOREOGRAPHER`
            - `limit`: Số lượng performer muốn lấy (mặc định: 8, tối đa: 50)

            **Response:**
            Trả về danh sách `BoostedPerformerResponse` với:
            - Thông tin Provider (DANCER hoặc CHOREOGRAPHER)
            - Avatar, tên, rating, etc.
            - Được sắp xếp theo độ ưu tiên Boost

            **Mục đích:**
            - Hiển thị trên homepage để thu hút customer
            - Tăng khả năng tiếp cận cho Provider đã mua Boost
            - Tạo cơ hội tiếp thị cho Provider

            **Lưu ý:**
            - Chỉ hiển thị các Provider đang có gói Boost active
            - Số lượng giới hạn để tránh làm homepage quá dài
            """)
    public ResponseEntity<List<BoostedPerformerResponse>> getBoostHighlights(
            @RequestParam(required = false) RoleEnum role,
            @RequestParam(defaultValue = "8") @Min(1) @Max(50) int limit) {
        return ok(subscriptionService.getBoostHighlightPerformers(role, limit));
    }

    @GetMapping("/booking-limit")
    @Operation(
            summary = "Kiểm tra booking limit của Provider dựa trên subscription",
            description =
                    """
            **Roles:** DANCER, CHOREOGRAPHER

            Provider kiểm tra booking limit (giới hạn số lượng booking) của mình dựa trên gói subscription đang sử dụng.

            **Response:**
            Trả về `ResponseData` với `BookingLimitResponse` chứa:
            - `currentActiveBookings`: Số lượng booking đang active hiện tại
            - `bookingLimit`: Giới hạn số lượng booking (null nếu không giới hạn)
            - `canAcceptNewBooking`: Có thể nhận booking mới không (true/false)
            - `subscriptionName`: Tên gói subscription đang sử dụng
            - `message`: Thông báo giải thích trạng thái

            **Mục đích:**
            - Provider biết mình có thể nhận thêm booking không
            - Hiển thị thông báo khi đạt giới hạn
            - Khuyến khích nâng cấp gói để tăng booking limit

            **Lưu ý:**
            - Booking limit phụ thuộc vào gói subscription
            - Gói cao cấp hơn thường có booking limit cao hơn hoặc không giới hạn
            - Khi đạt limit, Provider không thể accept booking mới cho đến khi hoàn thành booking hiện tại
            """)
    @PreAuthorize("hasAnyRole('DANCER', 'CHOREOGRAPHY')")
    public ResponseEntity<ResponseData> getBookingLimit() {
        var user = authService.getCurrentUser();
        var limitInfo = bookingLimitService.getBookingLimitInfo(user);

        BookingLimitResponse response = BookingLimitResponse.builder()
                .currentActiveBookings(limitInfo.currentActiveBookings())
                .bookingLimit(limitInfo.bookingLimit())
                .canAcceptNewBooking(limitInfo.canAcceptNewBooking())
                .subscriptionName(limitInfo.subscriptionName())
                .message(
                        limitInfo.canAcceptNewBooking()
                                ? "Bạn có thể nhận booking mới"
                                : String.format(
                                        "Bạn đã đạt giới hạn %d booking. Vui lòng hoàn thành các booking hiện tại trước khi nhận booking mới.",
                                        limitInfo.bookingLimit() != null ? limitInfo.bookingLimit() : 0))
                .build();

        return ok(ResponseData.builder()
                .code(200)
                .message("Thành công")
                .result(response)
                .build());
    }
}
