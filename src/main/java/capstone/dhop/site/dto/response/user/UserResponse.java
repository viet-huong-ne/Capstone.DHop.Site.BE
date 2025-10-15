package capstone.dhop.site.dto.response.user;

import capstone.dhop.site.dto.response.role.RoleResponse;
import capstone.dhop.site.model.User;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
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
    private Integer age;
    private String avatar;
    private String email;
    private String name;
    private String phone;
    private boolean active;
    private List<RoleResponse> role;
    private Boolean profileEmpty;
    private BigDecimal walletBalance;

    public static UserResponse ofUser(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .name(user.getName())
                .phone(user.getPhone())
                .active(user.isActive())
                .age(user.getAge())
                .role(user.getRoles().stream()
                        .map(response ->
                                RoleResponse.builder().name(response.getName()).build())
                        .toList())
                .profileEmpty(null)
                .build();
    }
}
