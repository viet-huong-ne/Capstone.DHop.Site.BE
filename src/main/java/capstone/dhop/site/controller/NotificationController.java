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
@Tag(name = "Notification Controller", description = "APIs for managing user notifications")
class NotificationController {

    private final NotificationService notificationService;
    private final PaginationService paginationService;

    @PostMapping
    @Operation(summary = "Send notification to specific users with UserUUID")
    ResponseEntity<NotificationResponse> createNotifications(@RequestBody NotificationRequest request) {
        return ResponseEntity.status(201).body(notificationService.createNotification(request));
    }

    @GetMapping
    @Operation(
            summary = "Get all notifications for current user",
            description =
                    "Retrieves paginated notifications for the authenticated user, ordered by creation date (newest first)")
    ResponseEntity<PageResponse<List<NotificationResponse>>> getNotifications(
            @RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "20") int pageSize) {

        PageResponse<List<NotificationResponse>> response = paginationService.getPaginatedResponse(
                pageNo, pageSize, null, pageable -> notificationService.getNotifications(pageNo, pageSize));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/unread-count")
    @Operation(
            summary = "Get unread notification count",
            description = "Returns the count of unread notifications for the current user")
    ResponseEntity<ResponseData> getUnreadNotificationCount() {
        return ResponseEntity.ok(notificationService.getUnreadNotificationCount());
    }

    @PatchMapping("/{notificationId}/read")
    @Operation(summary = "Mark notification as read", description = "Marks a specific notification as read")
    ResponseEntity<Void> markNotificationAsRead(@PathVariable String notificationId) {
        notificationService.markNotificationAsRead(notificationId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/read-all")
    @Operation(
            summary = "Mark all notifications as read",
            description = "Marks all notifications for the current user as read")
    ResponseEntity<Void> markAllNotificationsAsRead() {
        notificationService.markAllNotificationAsRead();
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{notificationId}")
    @Operation(summary = "Delete notification", description = "Deletes a specific notification")
    ResponseEntity<Void> deleteNotification(@PathVariable String notificationId) {
        notificationService.deleteNotification(notificationId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(summary = "Delete all notifications", description = "Deletes all notifications for the current user")
    ResponseEntity<Void> deleteAllNotifications() {
        notificationService.deleteAllNotification();
        return ResponseEntity.noContent().build();
    }
}
