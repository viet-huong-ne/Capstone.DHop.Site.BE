package capstone.dhop.site.dto.request.performance;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PerformanceRequest {

    private String description;

    private List<String> images;

    private List<String> videos;
}
