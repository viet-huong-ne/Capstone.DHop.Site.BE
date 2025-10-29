package capstone.dhop.site.dto.response.chat_box;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class RecommendationRequest {
    private String role;
    private String danceType;
    private String location;
    private BigDecimal maxPrice;
    private boolean isRecommendation;
}
