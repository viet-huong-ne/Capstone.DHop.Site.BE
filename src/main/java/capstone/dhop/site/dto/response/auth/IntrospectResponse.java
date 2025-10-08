package capstone.dhop.site.dto.response.auth;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class IntrospectResponse {
    private boolean valid;
    private String userUUID;
}
