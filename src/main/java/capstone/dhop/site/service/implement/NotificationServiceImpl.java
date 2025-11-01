package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.payload.NotificationPayload;
import capstone.dhop.site.service.interfaces.NotificationService;
import com.corundumstudio.socketio.SocketIOServer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Notification Service")
class NotificationServiceImpl implements NotificationService {

    private final SocketIOServer server;
    private static final String NOTIFICATION_EVENT = "new_notification";

    @Override
    public void sendNotificationToUser(String userUUID, NotificationPayload payload) {
        if (userUUID == null || userUUID.isEmpty()) {
            log.warn("Không thể gửi thông báo: userUUID rỗng.");
            return;
        }

        server.getRoomOperations(userUUID).sendEvent(NOTIFICATION_EVENT, payload);
    }
}
