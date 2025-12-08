package capstone.dhop.site.dto.response.staff;

import capstone.dhop.site.model.enums.RoleEnum;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StaffDetailResponse {
    private Long id;
    private String userUUID;
    private String name;
    private String email;
    private String avatar;
    private RoleEnum role;
    private String statusDes;
}
