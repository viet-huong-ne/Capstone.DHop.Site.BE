package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import capstone.dhop.site.model.Performance;
import org.springframework.stereotype.Component;

@Component
public class PerformanceMapper {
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
