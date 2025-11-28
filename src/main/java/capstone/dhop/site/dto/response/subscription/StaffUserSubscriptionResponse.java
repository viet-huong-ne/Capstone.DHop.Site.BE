package capstone.dhop.site.dto.response.subscription;

import capstone.dhop.site.model.enums.RoleEnum;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StaffUserSubscriptionResponse {

    private Long userSubscriptionId;
    private Instant purchasedAt;
    private Instant activatedAt;
    private Instant expiredAt;
    private Boolean active;
    private String statusName;

    private Long subscriptionId;
    private String subscriptionCode;
    private String subscriptionDisplayName;
    private String subscriptionDescription;
    private Integer subscriptionDurationDays;
    private BigDecimal subscriptionPrice;

    private BigDecimal transactionAmount;
    private String transactionNote;

    private Long userId;
    private String userUuid;
    private String userName;
    private String email;
    private String phone;
    private String avatar;
    private RoleEnum role;

    // Dancer specific
    private String danceCrewName;
    private Integer dancerTeamSize;
    private Integer dancerYearExperience;
    private BigDecimal dancerServicePrice;

    // Choreographer specific
    private String choreographerNickName;
    private Integer choreographerYearExperience;
    private BigDecimal choreographerServicePrice;
}

