package capstone.dhop.site.dto.response.chat_box;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RecommendationResponse {
    private String style;
    private String location;
    private BigDecimal maxPrice;
}
