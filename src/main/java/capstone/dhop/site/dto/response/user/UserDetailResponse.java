package capstone.dhop.site.dto.response.user;

import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserDetailResponse {
    private Long id;
    private String userUUID;
    private String name;
    private String email;
    private String avatar;
    private RoleEnum role;

    public static UserDetailResponse from(User u) {
        return UserDetailResponse.builder()
                .id(u.getId())
                .name(u.getName())
                .userUUID(u.getUserUUID())
                .email(u.getEmail())
                .avatar(u.getAvatar())
                .role(u.hasRole(RoleEnum.CHOREOGRAPHY) ? RoleEnum.CHOREOGRAPHY : RoleEnum.DANCER)
                .build();
    }
}
