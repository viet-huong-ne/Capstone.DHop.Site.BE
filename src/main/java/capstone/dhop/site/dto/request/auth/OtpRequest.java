package capstone.dhop.site.dto.request.auth;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpRequest {
    @NotBlank
    @ErrorKey(@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.EMAIL_NOT_NULL))
    private String email;

    @NotBlank
    @ErrorKey(@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.OTP_NOT_NULL))
    private String otp;
}
