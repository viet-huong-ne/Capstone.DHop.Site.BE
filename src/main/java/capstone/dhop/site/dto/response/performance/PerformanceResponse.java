package capstone.dhop.site.dto.response.performance;

import capstone.dhop.site.model.Performance;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;

@Getter
@Builder
public class PerformanceResponse {

    private long id;

    private String description;

    private Set<String> videos;

    private Set<String> images;

    private String status;

    public static PerformanceResponse from(Performance performance) {
        return PerformanceResponse.builder()
                .id(performance.getId())
                .description(performance.getDescription())
                .images(performance.getImages())
                .videos(performance.getVideos())
                .status(performance.getStatus().getStatusName())
                .build();
    }
}
