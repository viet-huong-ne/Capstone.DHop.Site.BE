package capstone.dhop.site.dto.request.auth;

import java.util.Map;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EmailRequest {
    private String to;
    private String subject;
    private String template;
    private Map<String, Object> variables;
}
