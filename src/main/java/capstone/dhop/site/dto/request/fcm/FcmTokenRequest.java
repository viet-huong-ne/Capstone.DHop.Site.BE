package capstone.dhop.site.dto.request.fcm;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FcmTokenRequest {

    @NotBlank(message = "FCM token không được để trống")
    @Schema(example = "dGhpcyBpcyBhIGZha2UgZmNtIHRva2Vu...", description = "FCM device token")
    private String token;
}
