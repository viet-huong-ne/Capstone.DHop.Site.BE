package capstone.dhop.site.dto.response.subscription;

import java.math.BigDecimal;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SubscriptionResponse {
    private Long id;
    private String content;
    private Integer duration;
    private String name;
    private BigDecimal price;
    private String statusName;
}
