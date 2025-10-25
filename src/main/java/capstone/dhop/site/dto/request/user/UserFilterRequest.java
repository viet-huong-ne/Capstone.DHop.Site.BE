package capstone.dhop.site.dto.request.user;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserFilterRequest {
    private String name;
    private List<Long> danceTypes;
    private List<Long> areas;
}
