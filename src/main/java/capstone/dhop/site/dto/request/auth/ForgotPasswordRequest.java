package capstone.dhop.site.dto.request.auth;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForgotPasswordRequest {
    @NotBlank
    @ErrorKey(@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.EMAIL_NOT_NULL))
    private String email;
}
