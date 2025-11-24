package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.dto.request.notification.notification.NotificationResponse;
import org.springframework.data.domain.Page;

public interface NotificationService {
    void createNotification(NotificationRequest request);

    Page<NotificationResponse> getNotifications(int pageNo, int pageSize);

    void markNotificationAsRead(String notificationId);

    void markAllNotificationAsRead();

    void deleteNotification(String notificationId);

    void deleteAllNotification();

    long getUnreadNotificationCount();
}
