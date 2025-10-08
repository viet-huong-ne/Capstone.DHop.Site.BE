package capstone.dhop.site.dto.request.auth;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OtpRequest {
    private String email;
    private String otp;
}
