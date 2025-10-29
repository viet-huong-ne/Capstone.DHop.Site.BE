package capstone.dhop.site.dto.response.chat_box;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class RecommendationResponse {
    private String style;
    private String location;
    private BigDecimal maxPrice;
}
