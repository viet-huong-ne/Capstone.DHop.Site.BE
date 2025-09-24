package capstone.dhop.site.constant;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "dhop.security")
public class SecurityProperties {
    private String[] publicEndpoints;
    private String[] allowedOrigins;
    private String frontendUrl;
    private String backendUrl;
}
