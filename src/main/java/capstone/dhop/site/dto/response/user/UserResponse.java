package capstone.dhop.site.dto.response.user;

import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.dancer.DancerDetailResponse;
import capstone.dhop.site.model.enums.RoleEnum;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.*;

/**
 * DTO for {@link capstone.dhop.site.model.User}
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse implements Serializable {
    private Long id;
    private String userUUID;
    private String avatar;
    private String email;
    private String name;
    private String phone;
    private boolean active;
    private RoleEnum role;
    private Boolean profileEmpty;
    private BigDecimal walletBalance;
    private ChoreographerDetailResponse choreography;
    private DancerDetailResponse dancer;
    private Double averageRating;
    private Boolean canAcceptNewBooking; // Có thể nhận booking mới không (dựa trên booking limit)
}
