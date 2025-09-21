package capstone.dhop.site.dto.request;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;

@Getter
@Builder
public class EmailRequest {
    private String to;
    private String subject;
    private String template;
    private Map<String, Object> variables;
}
