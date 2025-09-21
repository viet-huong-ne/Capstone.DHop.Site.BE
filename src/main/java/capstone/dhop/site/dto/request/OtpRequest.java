package capstone.dhop.site.dto.request;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OtpRequest {
    private String email;
    private String otp;
}
