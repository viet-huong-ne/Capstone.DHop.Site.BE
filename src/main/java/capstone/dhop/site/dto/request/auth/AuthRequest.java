package capstone.dhop.site.dto.request.auth;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Auth request payload")
public class AuthRequest {
    @NotBlank
    @Schema(example = "admin@gmail.com")
    @ErrorKey(@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.EMAIL_NOT_NULL))
    private String email;

    @Schema(example = "DHopSite!@2025")
    @NotBlank
    @Size(min = 8)
    @ErrorKey(
            {@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.PASSWORD_NOT_BLANK),
                    @ErrorKey.Mapping(constraint = Size.class, error = ErrorConstant.PASSWORD_LENGTH)}
    )
    private String password;
}
