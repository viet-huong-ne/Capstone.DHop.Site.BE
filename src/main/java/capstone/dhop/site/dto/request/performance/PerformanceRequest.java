package capstone.dhop.site.dto.request.performance;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class PerformanceRequest {

    private String description;

    private List<String> images;

    private List<String> videos;
}
