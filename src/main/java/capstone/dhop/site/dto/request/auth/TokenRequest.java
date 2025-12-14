package capstone.dhop.site.dto.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Token request payload")
public class TokenRequest {
    @Schema(example = "asjdklajsdlkjalksjdj")
    private String token;
}
