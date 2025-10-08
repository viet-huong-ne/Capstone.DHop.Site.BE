package capstone.dhop.site.dto.request.subscription;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserSubscriptionRequest {
    @NotNull(message = "Subscription ID is required")
    private Long subscriptionId;

    @NotNull(message = "User ID is required")
    private Long userId;
}
