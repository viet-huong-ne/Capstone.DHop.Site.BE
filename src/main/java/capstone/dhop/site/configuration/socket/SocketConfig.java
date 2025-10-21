package capstone.dhop.site.configuration.socket;

import com.corundumstudio.socketio.SocketIOServer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class SocketConfig {

    @Value("${dhop.security.frontendUrl}")
    private String frontendUrl;

    @Bean(destroyMethod = "stop")
    public SocketIOServer socketIOServer() {
        var configuration = new com.corundumstudio.socketio.Configuration();
        configuration.setHostname("0.0.0.0");
        configuration.setPort(8099);
        configuration.setOrigin(frontendUrl);
        return new SocketIOServer(configuration);
    }
}
