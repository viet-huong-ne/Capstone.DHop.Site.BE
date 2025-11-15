package capstone.dhop.site.dto.response.subscription;

import java.math.BigDecimal;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SubscriptionResponse {
    private Long id;
    private String content;
    private Integer duration;
    private String name;
    private BigDecimal price;
    private String statusName;
    private Set<SubscriptionPermissionResponse> permissions;
}
