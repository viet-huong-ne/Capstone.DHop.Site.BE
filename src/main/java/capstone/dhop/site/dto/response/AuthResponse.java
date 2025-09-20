package capstone.dhop.site.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "AuthResponse payload: accessToken and refreshToken")
public class AuthResponse {
    @Schema(example = "jdoasjdjaisojdoajsd")
    private String accessToken;
    
    @Schema(example = "jdoasjdjaisojdoajsd")
    private String refreshToken;
}
