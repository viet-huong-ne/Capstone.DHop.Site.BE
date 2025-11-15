package capstone.dhop.site.dto.request.subscription;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SubscriptionPermissionRequest {
    private String permission;
    private Integer value;
}
