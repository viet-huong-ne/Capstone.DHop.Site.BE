package capstone.dhop.site.constant;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "dhop.application.constant")
public class ApplicationConstant {

    private String scope;
    private String type;
    private String access;
    private String refresh;
    private String role;
    private int maxRefreshToken;
    private int maxAge;
    private String adminEmail;
    private String adminRole;
    private String adminPassword;
    private String min;
    private String value;
    private int firstIndex;

}
