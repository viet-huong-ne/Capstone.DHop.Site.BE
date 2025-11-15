package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.subscription.SubscriptionPermissionRequest;
import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.SubscriptionMapper;
import capstone.dhop.site.service.interfaces.SubscriptionService;
import capstone.dhop.site.service.interfaces.UserSubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

import static org.springframework.http.ResponseEntity.noContent;
import static org.springframework.http.ResponseEntity.ok;

@RestController
@RequiredArgsConstructor
@RequestMapping("/subscription")
@Tag(name = "Subscription Controller")
class SubscriptionController {
    private final SubscriptionService subscriptionService;
    private final UserSubscriptionService userSubscriptionService;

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

    @PostMapping("/success")
    public ResponseEntity<ResponseData> successCheckout(
            @RequestParam(value = "status") String payOsStatus, @RequestParam(value = "orderCode") Long orderCode) {
        return ok(userSubscriptionService.userBuySubscription(payOsStatus, orderCode));
    }

    @PostMapping("/fail")
    public ResponseEntity<ResponseData> failCheckout(
            @RequestParam(value = "status") String payOsStatus, @RequestParam(value = "orderCode") Long orderCode) {
        return ok(userSubscriptionService.userCancelBuySubscription(payOsStatus, orderCode));
    }
}
