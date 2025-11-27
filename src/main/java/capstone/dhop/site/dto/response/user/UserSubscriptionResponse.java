package capstone.dhop.site.dto.response.user;

import capstone.dhop.site.dto.response.subscription.SubscriptionPermissionResponse;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.Set;

@Getter
@Builder
public class UserSubscriptionResponse {
    private Long id;
    private Instant fromDate;
    private Instant toDate;
    private String statusName;
    private String subscriptionName;
    private String name;
    private String content;
    private Integer duration;
    private Set<SubscriptionPermissionResponse> permissions;
}
