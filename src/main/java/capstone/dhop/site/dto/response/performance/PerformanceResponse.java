package capstone.dhop.site.dto.response.performance;

import java.util.Set;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PerformanceResponse {

    private long id;

    private String description;

    private Set<String> videos;

    private Set<String> images;

    private String status;
}
