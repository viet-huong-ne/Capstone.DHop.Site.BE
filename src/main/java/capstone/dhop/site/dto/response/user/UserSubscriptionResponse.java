package capstone.dhop.site.dto.response.user;

import java.time.Instant;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserSubscriptionResponse {
    private Long id;
    private Instant fromDate;
    private Instant toDate;
    private String statusName;
    private String subscriptionName;
    private String name;
}
