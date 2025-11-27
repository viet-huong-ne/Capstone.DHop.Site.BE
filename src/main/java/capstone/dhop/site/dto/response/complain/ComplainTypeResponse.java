package capstone.dhop.site.dto.response.complain;

import capstone.dhop.site.model.enums.RoleEnum;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ComplainTypeResponse {
    private String type;
    private String description;
    private List<RoleEnum> roles;
}

