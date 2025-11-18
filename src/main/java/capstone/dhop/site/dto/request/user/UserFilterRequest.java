package capstone.dhop.site.dto.request.user;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserFilterRequest {
    private String name;
}
