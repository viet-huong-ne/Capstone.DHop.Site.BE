package capstone.dhop.site.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Token request payload")
public class TokenRequest {
    @Schema(example = "asjdklajsdlkjalksjdj")
    private String token;
}
