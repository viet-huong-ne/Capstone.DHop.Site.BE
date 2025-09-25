package capstone.dhop.site.dto.response;

import java.math.BigDecimal;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
// @Schema(description = "AuthResponse payload: accessToken and refreshToken")
public class SubscriptionResponse {
    private Long id;
    private String content;

    private Integer duration;

    private String name;

    private BigDecimal price;

    private String status;
}
