package capstone.dhop.site.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
@Getter
@Builder
public class UserSubscriptionRequest {
    @NotNull(message = "Subscription ID is required")
    private Long subscriptionId;

    @NotNull(message = "User ID is required")
    private Long userId;
}
