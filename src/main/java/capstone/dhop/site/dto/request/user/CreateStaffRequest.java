package capstone.dhop.site.dto.request.user;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreateStaffRequest {
    private String email;
    private String password;
    private String name;
    private String phone;
    private String avatar;
}
