package capstone.dhop.site.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class IntrospectResponse {
    private boolean valid;
    private String userId;
    private String email;
}
