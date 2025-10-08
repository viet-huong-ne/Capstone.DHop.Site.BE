package capstone.dhop.site.dto.response.auth;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ForgotPasswordResponse {
    private String resetToken;
}
