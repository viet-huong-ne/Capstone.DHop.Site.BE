package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.request.subscription.UpdateSubscriptionRequest;
import capstone.dhop.site.dto.request.subscription.UserSubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.dto.response.user.UserSubscriptionResponse;
import capstone.dhop.site.service.interfaces.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/subscription")
@Tag(name = "Subscription Controller")
public class SubscriptionController {
    private final SubscriptionService subscriptionService;

    @GetMapping()
    @Operation(summary = "Lấy toàn bộ subscription")
    public ResponseEntity<ArrayList<SubscriptionResponse>> getAllSubscription() {
        try {
            ArrayList<SubscriptionResponse> result = subscriptionService.getAllSubscription();
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping()
    @Operation(summary = "Tạo subscription")
    public ResponseEntity<SubscriptionResponse> addSubscription(
            @Valid @RequestBody SubscriptionRequest subscriptionRequest) {
        try {
            SubscriptionResponse result = subscriptionService.addSubscription(subscriptionRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PatchMapping()
    @Operation(summary = "Update subscription")
    public ResponseEntity<SubscriptionResponse> updateSubscription(@RequestBody UpdateSubscriptionRequest model) {
        try {
            SubscriptionResponse response = subscriptionService.updateSubscription(model);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa subscription theo ID")
    public ResponseEntity<Void> deleteSubscription(@PathVariable Long id) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy subscription theo ID")
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable Long id) {
        SubscriptionResponse response = subscriptionService.getSubscription(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/membership")
    @Operation(summary = "đăng kí gói thành viên")
    public ResponseEntity<UserSubscriptionResponse> subcribeMembership(@RequestBody UserSubscriptionRequest model) {
        UserSubscriptionResponse response = subscriptionService.subcribeMembership(model);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
