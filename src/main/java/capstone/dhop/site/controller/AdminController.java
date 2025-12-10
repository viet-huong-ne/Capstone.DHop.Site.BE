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
@Tag(name = "Admin Controller", description = "Administration endpoints for areas and users")
class AdminController {

    private final AreaService areaService;
    private final UserService userService;
    private final PaginationService paginationService;
    private final AdminService adminService;
    private final PlatformWalletService platformWalletService;
    private final MetaDataService metaDataService;

    @GetMapping("/areas")
    @Operation(summary = "Get all areas")
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<List<AreaResponse>> getAllAreas() {
        return ok(areaService.getAreas());
    }

    @GetMapping("/areas/{areaId}")
    @Operation(summary = "Get area by id")
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<AreaResponse> getAreaById(@PathVariable Long areaId) {
        return ok(areaService.getAreaById(areaId));
    }

    @PostMapping("/areas")
    @Operation(summary = "Create a new area")
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<AreaResponse> createArea(@RequestBody AreaRequest request) {
        return ResponseEntity.status(201).body(areaService.createArea(request));
    }

    @PutMapping("/areas/{areaId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an existing area")
    ResponseEntity<Void> updateArea(@PathVariable Long areaId, @RequestBody AreaRequest request) {
        areaService.updateArea(areaId, request);
        return ok().build();
    }

    @PutMapping("/areas/{areaId}/disable")
    @Operation(summary = "Disable an area")
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<Void> disableArea(@PathVariable Long areaId) {
        areaService.disableArea(areaId);
        return ok().build();
    }

    @GetMapping("/areas/cities")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all cities (areas with city type)")
    ResponseEntity<List<AreaResponse>> getAllCities() {
        return ok(areaService.getAllAreaCity());
    }

    @PostMapping("/users/create")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a staff account")
    ResponseEntity<ResponseData> createStaffAccount(@RequestBody CreateStaffRequest request) {
        return ResponseEntity.status(201).body(adminService.createStaff(request));
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get paginated list of users")
    ResponseEntity<PageResponse<List<UserDetailResponse>>> getAllUsers(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ok(
                paginationService.getPaginatedResponse(pageNo, pageSize, sortBy, pageable -> userService.getAllUser()));
    }

    @GetMapping("/staffs")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get paginated list of staff")
    ResponseEntity<PageResponse<List<StaffDetailResponse>>> getStaff(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        return ok(paginationService.getPaginatedResponse(
                pageNo, pageSize, sortBy, pageable -> userService.getAllStaff()));
    }

    @PatchMapping("/users/{userId}/re-active")
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<Void> reActiveUser(@PathVariable Long userId) {
        adminService.reactiveUser(userId);
        return noContent().build();
    }

    @PatchMapping("/users/{userId}/ban")
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<Void> banUser(@PathVariable Long userId) {
        adminService.banUser(userId);
        return noContent().build();
    }

    @PostMapping("/users/{userId}/delete")
    ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        adminService.deleteUser(userId);
        return noContent().build();
    }

    @GetMapping("/dashboard/metrics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get admin dashboard metrics")
    ResponseEntity<AdminDashBoardResponse> getDashboardMetrics() {
        return ok(adminService.getDashBoardMetrics());
    }

    @PostMapping("/platform-fees/settle")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Settle platform fees from staff wallets to admin wallet")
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
    @Operation(summary = "Get platform wallet balance and recent transactions")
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
    @Operation(summary = "Get platform wallet transaction history")
    ResponseEntity<PageResponse<List<PlatformWalletTransactionResponse>>> getPlatformWalletTransactions(
            @RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "10") int pageSize) {
        return ok(platformWalletService.getPlatformWalletTransactions(pageNo, pageSize));
    }

    @PostMapping("/sync/dancer")
    @Operation(summary = "Sync all dancer to meta data pgvector")
    ResponseEntity<ResponseData> syncDancerMetaData() {
        metaDataService.syncAllDancerToMetaData();
        return ok(ResponseData.builder().message("Thành công").build());
    }

    @PostMapping("/sync/choreographer")
    @Operation(summary = "sync all choreographer to meta data pgvector")
    ResponseEntity<ResponseData> syncChoreographerMetaData() {
        metaDataService.syncAllChoreographerToMetaData();
        return ok(ResponseData.builder().message("Thành công").build());
    }
}
