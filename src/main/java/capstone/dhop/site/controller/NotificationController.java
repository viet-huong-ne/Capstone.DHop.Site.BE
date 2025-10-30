package capstone.dhop.site.controller;

import capstone.dhop.site.dto.payload.NotificationPayload;
import capstone.dhop.site.dto.payload.NotificationType;
import capstone.dhop.site.service.interfaces.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notifications")
class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/{userUUID}")
    void sendNotification(@PathVariable String userUUID) {
        notificationService.sendNotificationToUser(
                userUUID,
                NotificationPayload.builder()
                        .title("DHop Site")
                        .type(NotificationType.info)
                        .message("Welcome to DHop Site")
                        .build());
    }
}
