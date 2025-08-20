package capstone.dhop.site.constant;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "dhop.site")
public class ApplicationProperties {
    private String jwtKey;
    private long validDuration;
    private String issuer;
    private long refreshableDuration;
    private List<String> publicEndpoints;
    private List<String> allowedOrigins;
    private Map<String, String> tokenTypes;
}
