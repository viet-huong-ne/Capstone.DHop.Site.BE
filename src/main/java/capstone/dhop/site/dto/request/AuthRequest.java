package capstone.dhop.site.dto.request;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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

    @Schema(example = "admin")
    private String password;
}
