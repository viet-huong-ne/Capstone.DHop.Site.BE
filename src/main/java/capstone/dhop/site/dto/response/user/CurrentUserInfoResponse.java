package capstone.dhop.site.dto.response.user;

import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.dancer.DancerDetailResponse;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.model.enums.RoleEnum;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Set;

@Getter
@Setter
@Builder
public class CurrentUserInfoResponse {
    private Long id;
    private String userUUID;
    private Integer age;
    private String avatar;
    private String email;
    private String name;
    private String phone;
    private boolean active;
    private RoleEnum role;
    private Boolean profileEmpty;
    private Boolean performanceEmpty;
    private boolean isProfileCompleted;
    private BigDecimal walletBalance;
    private ChoreographerDetailResponse choreography;
    private DancerDetailResponse dancer;
    private Set<SubscriptionResponse> subscriptions;
}
