package capstone.dhop.site.constant;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "dhop.security")
public class SecurityProperties {
    private String[] publicEndpoints;
    private List<String> allowedOrigins;
}
