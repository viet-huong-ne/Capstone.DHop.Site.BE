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
}
