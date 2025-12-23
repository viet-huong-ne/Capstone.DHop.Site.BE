package capstone.dhop.site.dto.response.user;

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
    /** Tên trạng thái trong bảng status, ví dụ: USER_ACTIVE, USER_BANNED, ... */
    private String status;

    /** Cho FE biết user này đang bị ban hay không (true nếu status = USER_BANNED) */
    private boolean banned;
}
