package capstone.dhop.site.dto.request.auth;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ForgotPasswordRequest {
    private String email;
}
