package capstone.dhop.site.dto.response.performance;

import capstone.dhop.site.model.Performance;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PerformanceResponse {

    private long id;

    private String description;

    private String mediaUrl;

    private String mediaType;

    private String purpose;

    private String status;

    public static PerformanceResponse from(Performance performance) {
        return PerformanceResponse.builder()
                .id(performance.getId())
                .description(performance.getDescription())
                .mediaUrl(performance.getMediaUrl())
                .purpose(performance.getPurpose())
                .mediaType(performance.getMediaType())
                .status(performance.getStatus().getStatusName())
                .build();
    }
}
