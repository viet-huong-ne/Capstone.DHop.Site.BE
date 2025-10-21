package capstone.dhop.site.dto.request.user;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class UserFilterRequest {
    private String name;
    private List<Long> danceTypes;
    private List<Long> areas;
}
