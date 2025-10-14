package capstone.dhop.site.dto.request.performance;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PerformanceRequest {

    private String description;

    private String mediaUrl;

    private String purpose;

    private String mediaType;
}
