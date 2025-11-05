package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.payload.NotificationPayload;

public interface NotificationService {
    void sendNotificationToUser(String userUUID, NotificationPayload payload);
}
