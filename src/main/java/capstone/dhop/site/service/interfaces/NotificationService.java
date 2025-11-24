package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.dto.request.notification.notification.NotificationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {
    void createNotification(NotificationRequest request);

    Page<NotificationResponse> getNotifications(Pageable pageable);

    void markNotificationAsRead(String notificationId);

    void markAllNotificationAsRead();

    void deleteNotification(String notificationId);

    void deleteAllNotification();

    long getUnreadNotificationCount();
}
