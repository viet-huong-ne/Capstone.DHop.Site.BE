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

@RestController
@RequiredArgsConstructor
@RequestMapping("/subscription")
@Tag(name = "Subscription Controller")
class SubscriptionController {
    private final SubscriptionService subscriptionService;
    private final UserSubscriptionService userSubscriptionService;
    private final BookingLimitService bookingLimitService;
    private final AuthService authService;

    @GetMapping
    @Operation(summary = "Lấy toàn bộ subscription")
    ResponseEntity<List<SubscriptionResponse>> getAllSubscription() {
        return ok(subscriptionService.getAllSubscriptions());
    }

    @PostMapping
    @Operation(summary = "Tạo subscription")
    @PreAuthorize("hasRole('ROLE_STAFF')")
    public ResponseEntity<SubscriptionResponse> addSubscription(
            @Valid @RequestBody SubscriptionRequest subscriptionRequest) {
        return ok(subscriptionService.createSubscription(subscriptionRequest));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Cập nhật subscription")
    @PreAuthorize("hasRole('ROLE_STAFF')")
    public ResponseEntity<SubscriptionResponse> updateSubscription(
            @PathVariable Long id, @Valid @RequestBody SubscriptionRequest request) {
        return ok(subscriptionService.updateSubscription(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa subscription theo ID")
    @PreAuthorize("hasRole('ROLE_STAFF')")
    public ResponseEntity<Void> deleteSubscription(@PathVariable Long id) {
        subscriptionService.deleteSubscription(id);
        return noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy subscription theo ID")
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable Long id) {
        return ok(subscriptionService
                .getSubscription(id)
                .map(SubscriptionMapper::build)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND)));
    }

    @PatchMapping("/{id}/permissions")
    @Operation(summary = "Thêm quyền cho subscription")
    @PreAuthorize("hasRole('ROLE_STAFF')")
    public ResponseEntity<SubscriptionResponse> addPermissions(
            @PathVariable Long id, @RequestBody Set<SubscriptionPermissionRequest> permissions) {
        return ok(subscriptionService.addPermissionToExistSubscription(id, permissions));
    }

    @DeleteMapping("/{id}/permissions/{permission}")
    @Operation(summary = "Xóa quyền của subscription")
    @PreAuthorize("hasRole('ROLE_STAFF')")
    public ResponseEntity<SubscriptionResponse> removePermission(
            @PathVariable Long id, @PathVariable String permission) {
        return ok(subscriptionService.removePermissionToExistsSubscription(id, permission));
    }

    @PostMapping("/buy/{id}")
    public ResponseEntity<ResponseData> buySubscription(@PathVariable Long id) {
        return ok(userSubscriptionService.checkoutUrlForSubscription(id));
    }

    @GetMapping("/info")
    ResponseEntity<Set<UserSubscriptionResponse>> getSubscriptionInfo() {
        return ok(userSubscriptionService.getCurrentUserSubscription());
    }

    @GetMapping("/staff/vip")
    @Operation(summary = "Staff - danh sách user mua gói VIP (dancer/choreographer)")
    @PreAuthorize("hasRole('ROLE_STAFF')")
    ResponseEntity<PageResponse<List<StaffUserSubscriptionResponse>>> getVipSubscribers(
            @RequestParam(defaultValue = "1", required = false) int pageNo,
            @RequestParam(defaultValue = "20", required = false) int pageSize,
            @RequestParam(required = false) RoleEnum role,
            @RequestParam(required = false) String sortBy) {
        return ok(subscriptionService.getVipMembershipSubscribers(pageNo, pageSize, role, sortBy));
    }

    @GetMapping("/staff/boost")
    @Operation(summary = "Staff - danh sách user mua gói đẩy tin")
    @PreAuthorize("hasRole('ROLE_STAFF')")
    ResponseEntity<PageResponse<List<StaffUserSubscriptionResponse>>> getBoostSubscribers(
            @RequestParam(defaultValue = "1", required = false) int pageNo,
            @RequestParam(defaultValue = "20", required = false) int pageSize,
            @RequestParam(required = false) RoleEnum role,
            @RequestParam(required = false) String sortBy) {
        return ok(subscriptionService.getBoostSubscribers(pageNo, pageSize, role, sortBy));
    }

    @GetMapping("/boost/highlight")
    @Operation(summary = "Danh sách performer đang mua gói đẩy tin để hiển thị ở homepage")
    public ResponseEntity<List<BoostedPerformerResponse>> getBoostHighlights(
            @RequestParam(required = false) RoleEnum role,
            @RequestParam(defaultValue = "8") @Min(1) @Max(50) int limit) {
        return ok(subscriptionService.getBoostHighlightPerformers(role, limit));
    }

    @GetMapping("/booking-limit")
    @Operation(summary = "Kiểm tra booking limit của user hiện tại dựa trên subscription")
    @PreAuthorize("hasAnyRole('ROLE_DANCER', 'ROLE_CHOREOGRAPHER')")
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
