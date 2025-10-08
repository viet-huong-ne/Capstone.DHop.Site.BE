package capstone.dhop.site.dto.response.role;

import capstone.dhop.site.model.enums.RoleEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RoleResponse {
    private RoleEnum name;
}
