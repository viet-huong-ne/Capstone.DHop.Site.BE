package capstone.dhop.site.dto.request.user;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserUpdateRequest {
    private String avatar;
    private String name;
    private String phone;
}
