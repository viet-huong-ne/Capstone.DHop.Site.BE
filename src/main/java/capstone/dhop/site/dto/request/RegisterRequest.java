package capstone.dhop.site.dto.request;

import capstone.dhop.site.model.enums.RoleEnum;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RegisterRequest {

    private String email;

    private String name;

    private String password;

    private RoleEnum role;
}
