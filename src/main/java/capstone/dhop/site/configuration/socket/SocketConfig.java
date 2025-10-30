package capstone.dhop.site.configuration.socket;

import com.corundumstudio.socketio.SocketIOServer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
class SocketConfig {

    @Value("${dhop.security.frontendUrl}")
    private String frontendUrl;

    @Value("${dhop.site.socketHost}")
    private String socketHost;

    @Value("${dhop.site.socketPort}")
    private int socketPort;

    @Bean(destroyMethod = "stop")
    public SocketIOServer socketIOServer() {
        var configuration = new com.corundumstudio.socketio.Configuration();
        configuration.setHostname(socketHost);
        configuration.setPort(socketPort);
        configuration.setOrigin(frontendUrl);
        return new SocketIOServer(configuration);
    }
}
