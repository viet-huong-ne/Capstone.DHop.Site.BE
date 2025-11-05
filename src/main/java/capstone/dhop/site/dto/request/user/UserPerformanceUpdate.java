package capstone.dhop.site.dto.request.user;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserPerformanceUpdate {
    private List<String> videos;
    private List<String> images;
}
