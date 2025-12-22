package capstone.dhop.site.dto.response.user;

import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.dancer.DancerDetailResponse;
import capstone.dhop.site.model.enums.RoleEnum;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CurrentUserInfoResponse {
    private Long id;
    private String userUUID;
    private Integer age;
    private boolean gender;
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
}
