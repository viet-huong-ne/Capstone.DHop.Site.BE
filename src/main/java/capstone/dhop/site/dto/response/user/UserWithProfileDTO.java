package capstone.dhop.site.dto.response.user;

import capstone.dhop.site.model.enums.RoleEnum;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserWithProfileDTO {
    private Long userId;
    private String userUUID;
    private String name;
    private String email;
    private boolean active;

    // Wallet
    private BigDecimal walletBalance;

    // Role
    private RoleEnum role;

    // Dancer profile
    private String dancerAbout;
    private BigDecimal dancerPrice;
    private Integer dancerTeamSize;

    // Choreography profile
    private String choreographyAbout;
    private BigDecimal choreographyPrice;
    private Integer choreographyExperience;

    public boolean isProfileEmpty() {
        if (role == RoleEnum.DANCER) {
            return dancerAbout == null && dancerPrice == null && dancerTeamSize == null;
        } else if (role == RoleEnum.CHOREOGRAPHY) {
            return choreographyAbout == null && choreographyPrice == null && choreographyExperience == null;
        }
        return false;
    }
}
