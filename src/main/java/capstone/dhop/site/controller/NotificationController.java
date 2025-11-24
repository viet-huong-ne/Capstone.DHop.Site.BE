package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.notification.notification.NotificationResponse;
import capstone.dhop.site.service.interfaces.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notifications")
@Tag(name = "Notification Controller", description = "APIs for managing user notifications")
class NotificationController {

    private final NotificationService notificationService;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "title", "type", "read");

    @GetMapping
    @Operation(summary = "Get all notifications for current user", description = "Retrieves paginated notifications for the authenticated user, ordered by creation date (newest first)")
    ResponseEntity<Page<NotificationResponse>> getNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Comma separated sort expression, e.g. createdAt,desc")
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        if (page < 0) {
            page = 0;
        }
        if (size <= 0) {
            size = 20;
        } else if (size > 100) {
            size = 100;
        }
        String[] sortParams = sort.split(",");
        String sortField = sortParams[0];
        if (!ALLOWED_SORT_FIELDS.contains(sortField)) {
            sortField = "createdAt";
        }
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));
        return ResponseEntity.ok(notificationService.getNotifications(pageable));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Get unread notification count", description = "Returns the count of unread notifications for the current user")
    ResponseEntity<Long> getUnreadNotificationCount() {
        return ResponseEntity.ok(notificationService.getUnreadNotificationCount());
    }

    @PatchMapping("/{notificationId}/read")
    @Operation(summary = "Mark notification as read", description = "Marks a specific notification as read")
    ResponseEntity<Void> markNotificationAsRead(@PathVariable String notificationId) {
        notificationService.markNotificationAsRead(notificationId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/read-all")
    @Operation(summary = "Mark all notifications as read", description = "Marks all notifications for the current user as read")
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
