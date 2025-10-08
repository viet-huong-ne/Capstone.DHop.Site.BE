package capstone.dhop.site.dto.request.auth;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ResetPasswordRequest {
    private String newPassword;
    private String token;
}
