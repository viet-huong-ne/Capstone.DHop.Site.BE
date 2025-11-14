package capstone.dhop.site.dto.response.subscription;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SubscriptionPermissionResponse {
    private String key;
    private Integer value;
}
