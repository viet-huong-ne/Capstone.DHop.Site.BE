package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.fcm.FirebaseNotificationRequest;
import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.model.nosql.Notification;

import java.util.List;

public interface FcmService {
    /**
     * Send push notification to a single user by userUUID
     */
    void sendNotificationToUser(String userUUID, Notification notificationRequest);

    /**
     * Send push notification to multiple users
     */
    //void sendNotificationToUsers(List<String> userUUIDs, NotificationRequest notificationRequest);

    /**
     * Send push notification to a single FCM token
     */
    void sendNotificationToToken(String token, FirebaseNotificationRequest notificationRequest);

    /**
     * Send push notification to multiple FCM tokens
     */
    void sendNotificationToTokens(String tokens, NotificationRequest notificationRequest);
}

