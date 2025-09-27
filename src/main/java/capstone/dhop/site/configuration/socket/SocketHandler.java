package capstone.dhop.site.configuration.socket;

import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.annotation.OnConnect;
import com.corundumstudio.socketio.annotation.OnDisconnect;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "Socket Handler")
public class SocketHandler {

    private final SocketIOServer server;

    @OnConnect
    public void onConnect(SocketIOClient client) {
        log.info("Client connected: {}", client.getSessionId());
    }

    @OnDisconnect
    public void onDisconnect(SocketIOClient client) {
        log.info("Client disconnected: {}", client.getSessionId());
    }

    @PostConstruct
    public void startServer() {
        server.addListeners(this);
        addConversationListeners();
        server.start();
        log.info("Socket server started");
    }

    @PreDestroy
    public void stopServer() {
        server.stop();
        log.info("Socket server stopped");
    }

    private void addConversationListeners() {
        // join room
        server.addEventListener("joinConversation", String.class, (client, conversationId, ackSender) -> {
            client.joinRoom(conversationId);
            log.info("Client {} joined room {}", client.getSessionId(), conversationId);
        });

        // leave room
        server.addEventListener("leaveConversation", String.class, (client, conversationId, ackSender) -> {
            client.leaveRoom(conversationId);
            log.info("Client {} left room {}", client.getSessionId(), conversationId);
        });
    }
}
