package capstone.dhop.site.controller;

import static org.springframework.http.ResponseEntity.noContent;
import static org.springframework.http.ResponseEntity.ok;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.area.AreaRequest;
import capstone.dhop.site.dto.request.user.CreateStaffRequest;
import capstone.dhop.site.dto.response.admin.AdminDashBoardResponse;
import capstone.dhop.site.dto.response.admin.SettlePlatformFeesResponse;
import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.platform.PlatformWalletSummaryResponse;
import capstone.dhop.site.dto.response.platform.PlatformWalletTransactionResponse;
import capstone.dhop.site.dto.response.staff.StaffDetailResponse;
import capstone.dhop.site.dto.response.user.UserDetailResponse;
import capstone.dhop.site.service.interfaces.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(
        name = "Admin Controller",
        description =
                """
        API dành riêng cho ADMIN quản trị hệ thống.

        **Các nhóm chức năng chính:**
        - Quản lý khu vực (Area): tạo/sửa/vô hiệu hóa khu vực, lấy danh sách city
        - Quản lý user & staff: tạo staff, ban/re-active/delete user, lấy danh sách user/staff
        - Dashboard: lấy số liệu tổng quan hệ thống
        - Ví nền tảng (platform wallet): xem số dư, lịch sử giao dịch, settle phí nền tảng
        - Đồng bộ dữ liệu meta (pgvector) cho Dancer/Choreographer phục vụ recommendation/search
        """)
class AdminController {

    private final AreaService areaService;
    private final UserService userService;
    private final PaginationService paginationService;
    private final AdminService adminService;
    private final PlatformWalletService platformWalletService;
    private final MetaDataService metaDataService;

    @GetMapping("/areas")
    @Operation(
            summary = "Lấy tất cả khu vực (ADMIN)",
            description =
                    """
            **Roles:** ADMIN

            Lấy full danh sách area (bao gồm cả đang active/inactive) để quản trị.
            """)
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<List<AreaResponse>> getAllAreas() {
        return ok(areaService.getAreas());
    }

    @GetMapping("/areas/{areaId}")
    @Operation(
            summary = "Lấy chi tiết một khu vực theo ID (ADMIN)",
            description =
                    """
            **Roles:** ADMIN

            Lấy chi tiết một area bất kỳ theo ID.

            **Path Parameters:**
            - `areaId`: ID khu vực
            """)
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<AreaResponse> getAreaById(@PathVariable Long areaId) {
        return ok(areaService.getAreaById(areaId));
    }

    @PostMapping("/areas")
    @Operation(
            summary = "Tạo mới khu vực (Area)",
            description =
                    """
            **Roles:** ADMIN

            Tạo mới một khu vực (thành phố/quận,...) để sử dụng ở phía user.

            **Request Body (`AreaRequest`):**
            - Thông tin tên khu vực, type, parentId (nếu có), ...
            """)
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<AreaResponse> createArea(@RequestBody AreaRequest request) {
        return ResponseEntity.status(201).body(areaService.createArea(request));
    }

    @PutMapping("/areas/{areaId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Cập nhật thông tin khu vực",
            description =
                    """
            **Roles:** ADMIN

            Chỉnh sửa lại tên/type/... của một area cụ thể.

            **Path Parameters:**
            - `areaId`: ID khu vực

            **Request Body (`AreaRequest`):**
            - Thông tin mới cần cập nhật.
            """)
    ResponseEntity<Void> updateArea(@PathVariable Long areaId, @RequestBody AreaRequest request) {
        areaService.updateArea(areaId, request);
        return ok().build();
    }

    @PutMapping("/areas/{areaId}/disable")
    @Operation(
            summary = "Vô hiệu hóa một khu vực",
            description =
                    """
            **Roles:** ADMIN

            Vô hiệu hóa một area (không cho user chọn trong form nữa). Thường là soft-disable.

            **Path Parameters:**
            - `areaId`: ID khu vực cần disable.
            """)
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<Void> disableArea(@PathVariable Long areaId) {
        areaService.disableArea(areaId);
        return ok().build();
    }

    @GetMapping("/areas/cities")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Lấy danh sách tất cả khu vực cấp City",
            description =
                    """
            **Roles:** ADMIN

            Lấy danh sách các area có type là CITY để quản trị cấu trúc khu vực.
            """)
    ResponseEntity<List<AreaResponse>> getAllCities() {
        return ok(areaService.getAllAreaCity());
    }

    @PostMapping("/users/create")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Tạo tài khoản Staff mới",
            description =
                    """
            **Roles:** ADMIN

            Tạo một user mới với role STAFF dùng cho việc vận hành hệ thống.

            **Request Body (`CreateStaffRequest`):**
            - Thông tin staff: email, password, name, phone, ...

            **Response (`ResponseData`):**
            - Thông tin staff vừa được tạo (hoặc message kết quả).
            """)
    ResponseEntity<ResponseData> createStaffAccount(@RequestBody CreateStaffRequest request) {
        return ResponseEntity.status(201).body(adminService.createStaff(request));
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Danh sách user (phân trang)",
            description =
                    """
            **Roles:** ADMIN

            Lấy danh sách tất cả user trong hệ thống (mọi role), có phân trang + sort.

            **Query Parameters:**
            - `pageNo`: Trang hiện tại (default: 1)
            - `pageSize`: Số phần tử mỗi trang (default: 10)
            - `sortBy`: Field sort (ví dụ: `createdAt,DESC`)

            **Response (`PageResponse<List<UserDetailResponse>>`):**
            - Danh sách user kèm thông tin chi tiết để quản trị.
            """)
    ResponseEntity<PageResponse<List<UserDetailResponse>>> getAllUsers(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ok(
                paginationService.getPaginatedResponse(pageNo, pageSize, sortBy, pageable -> userService.getAllUser()));
    }

    @GetMapping("/staffs")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Danh sách staff (phân trang)",
            description =
                    """
            **Roles:** ADMIN

            Lấy danh sách user có role STAFF trong hệ thống để quản lý nhân sự vận hành.
            """)
    ResponseEntity<PageResponse<List<StaffDetailResponse>>> getStaff(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ok(paginationService.getPaginatedResponse(
                pageNo, pageSize, sortBy, pageable -> userService.getAllStaff()));
    }

    @PatchMapping("/users/{userId}/re-active")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Re-active (mở khóa) tài khoản user",
            description =
                    """
            **Roles:** ADMIN

            Mở khóa lại tài khoản user đã bị ban/deactivate trước đó.

            **Path Parameters:**
            - `userId`: ID user
            """)
    ResponseEntity<ResponseData> reActiveUser(@PathVariable Long userId) {
        adminService.reactiveUser(userId);
        return ok(ResponseData.builder()
                .message("Cho phép người dùng sử dụng nển tảng, Thành công")
                .code(200)
                .build());
    }

    @PatchMapping("/users/{userId}/ban")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Ban (khóa) tài khoản user",
            description =
                    """
            **Roles:** ADMIN

            Khóa tài khoản user để không cho đăng nhập/sử dụng hệ thống.

            **Path Parameters:**
            - `userId`: ID user
            """)
    ResponseEntity<ResponseData> banUser(@PathVariable Long userId) {
        adminService.banUser(userId);
        return ok(ResponseData.builder()
                .message("Cấm người dùng sử dụng nển tảng, Thành công")
                .code(200)
                .build());
    }

    @PostMapping("/users/{userId}/delete")
    @Operation(
            summary = "Xóa tài khoản user (hard delete / logic delete)",
            description =
                    """
            **Roles:** ADMIN

            Xóa tài khoản user khỏi hệ thống (chi tiết là soft hay hard tùy implement trong service).

            **Path Parameters:**
            - `userId`: ID user
            """)
    ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        adminService.deleteUser(userId);
        return noContent().build();
    }

    @GetMapping("/dashboard/metrics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Lấy số liệu tổng quan cho dashboard admin",
            description =
                    """
            **Roles:** ADMIN

            Trả về các số liệu tổng quan dùng cho dashboard admin, ví dụ:
            - Số lượng user, booking, doanh thu, v.v.

            **Response (`AdminDashBoardResponse`):**
            - Các field thống kê được backend tổng hợp.
            """)
    ResponseEntity<AdminDashBoardResponse> getDashboardMetrics() {
        return ok(adminService.getDashBoardMetrics());
    }

    @PostMapping("/platform-fees/settle")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Thu phí nền tảng từ ví staff về ví admin",
            description =
                    """
            **Roles:** ADMIN

            Settle (kết toán) phần phí nền tảng mà staff đang giữ về ví nền tảng/admin.

            **Query Parameters:**
            - `staffUserId` (optional): Nếu truyền → settle cho 1 staff cụ thể, nếu không → settle cho tất cả staff.

            **Response (`ResponseData<SettlePlatformFeesResponse>`):**
            - Thông tin tổng kết settle (tổng tiền, danh sách staff, message, ...).
            """)
    ResponseEntity<ResponseData> settlePlatformFees(@RequestParam(required = false) Long staffUserId) {
        SettlePlatformFeesResponse response = adminService.settlePlatformFees(staffUserId);
        return ok(ResponseData.builder()
                .code(null)
                .message(response.getMessage())
                .result(response)
                .build());
    }

    @GetMapping("/platform-wallet")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @Operation(
            summary = "Lấy số dư và một vài giao dịch gần nhất của ví nền tảng",
            description =
                    """
            **Roles:** ADMIN, STAFF

            Lấy thông tin tổng quan ví nền tảng (platform wallet):
            - Số dư hiện tại
            - Một số giao dịch gần nhất (theo `recentLimit`)

            **Query Parameters:**
            - `recentLimit`: Số transaction gần nhất muốn lấy (default: 5)
            """)
    ResponseEntity<ResponseData> getPlatformWalletSummary(@RequestParam(defaultValue = "5") int recentLimit) {
        PlatformWalletSummaryResponse summary = platformWalletService.getPlatformWalletSummary(recentLimit);
        return ok(ResponseData.builder()
                .code(null)
                .message("Lấy thông tin ví nền tảng thành công")
                .result(summary)
                .build());
    }

    @GetMapping("/platform-wallet/transactions")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @Operation(
            summary = "Lịch sử giao dịch ví nền tảng (phân trang)",
            description =
                    """
            **Roles:** ADMIN, STAFF

            Lấy danh sách giao dịch ví nền tảng với phân trang.

            **Query Parameters:**
            - `pageNo`: Số trang (default: 1)
            - `pageSize`: Số phần tử mỗi trang (default: 10)

            **Response (`PageResponse<List<PlatformWalletTransactionResponse>>`):**
            - Danh sách giao dịch ví nền tảng.
            """)
    ResponseEntity<PageResponse<List<PlatformWalletTransactionResponse>>> getPlatformWalletTransactions(
            @RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "10") int pageSize) {
        return ok(platformWalletService.getPlatformWalletTransactions(pageNo, pageSize));
    }

    @PostMapping("/sync/dancer")
    @Operation(
            summary = "Đồng bộ toàn bộ dancer sang meta data (pgvector)",
            description =
                    """
            **Roles:** ADMIN (hoặc internal tool)

            Chạy batch sync tất cả dancer sang bảng meta (pgvector) để phục vụ search/recommendation.

            **Lưu ý:** Có thể là tác vụ nặng, không nên gọi liên tục từ FE.
            """)
    ResponseEntity<ResponseData> syncDancerMetaData() {
        metaDataService.syncAllDancerToMetaData();
        return ok(ResponseData.builder().message("Thành công").build());
    }

    @PostMapping("/sync/choreographer")
    @Operation(
            summary = "Đồng bộ toàn bộ choreographer sang meta data (pgvector)",
            description =
                    """
            **Roles:** ADMIN (hoặc internal tool)

            Chạy batch sync tất cả choreographer sang meta data (pgvector).
            """)
    ResponseEntity<ResponseData> syncChoreographerMetaData() {
        metaDataService.syncAllChoreographerToMetaData();
        return ok(ResponseData.builder().message("Thành công").build());
    }
}
