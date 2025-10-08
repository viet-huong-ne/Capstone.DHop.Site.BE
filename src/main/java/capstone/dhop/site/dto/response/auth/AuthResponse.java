package capstone.dhop.site.dto.response.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AuthResponse payload: accessToken and refreshToken")
public class AuthResponse {
    @Schema(example = "jdoasjdjaisojdoajsd")
    private String accessToken;

    @Schema(example = "jdoasjdjaisojdoajsd")
    private String refreshToken;
}
