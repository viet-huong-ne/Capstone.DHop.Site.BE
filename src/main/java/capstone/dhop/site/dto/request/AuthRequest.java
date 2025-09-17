package capstone.dhop.site.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Auth request payload: email and password")
public class AuthRequest {
    @Schema(example = "admin@gmail.com")
    private String email;

    @Schema(example = "admin")
    private String password;
}
