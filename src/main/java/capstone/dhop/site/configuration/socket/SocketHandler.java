package capstone.dhop.site.configuration.socket;

import capstone.dhop.site.dto.request.IntrospectRequest;
import capstone.dhop.site.dto.response.IntrospectResponse;
import capstone.dhop.site.model.nosql.Session;
import capstone.dhop.site.service.interfaces.SessionService;
import capstone.dhop.site.service.interfaces.TokenService;
import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.annotation.OnConnect;
import com.corundumstudio.socketio.annotation.OnDisconnect;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "Socket Handler")
public class SocketHandler {

    private final SocketIOServer server;
    private final TokenService tokenService;
    private final SessionService sessionService;

    @OnConnect
    public void onConnect(SocketIOClient client) {
        String token = client.getHandshakeData().getSingleUrlParam("token");

        log.info("Client connected: {} - Token: {}", client.getSessionId(), token.isEmpty());

        IntrospectResponse introspectResponse = tokenService.introspectToken(
                IntrospectRequest.builder().token(token).build());
        if (introspectResponse != null) {
            if (introspectResponse.isValid()) {
                log.info("Client connected: {}", client.getSessionId());

                Session session = Session.builder()
                        .sessionId(client.getSessionId().toString())
                        .userUUID(introspectResponse.getUserUUID())
                        .createdAt(Instant.now())
                        .build();

                sessionService.create(session);
            } else {
                log.info("Client JWT not valid: {}", client.getSessionId());
                client.disconnect();
            }
        }
    }

    @OnDisconnect
    public void onDisconnect(SocketIOClient client) {
        log.info("Client disconnected: {}", client.getSessionId());
        sessionService.deleteSession(client.getSessionId().toString());
    }

    @PostConstruct
    public void startServer() {
        server.addListeners(this);
        server.start();
        log.info("Socket server started");
    }

    @PreDestroy
    public void stopServer() {
        server.stop();
        log.info("Socket server stopped");
    }
}
