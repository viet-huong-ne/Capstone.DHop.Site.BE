package capstone.dhop.site.dto.response.chat_box;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class RecommendationRequest {
    private String role;
    private String danceType;
    private String location;
    private BigDecimal maxPrice;
    private boolean isRecommendation;
}
