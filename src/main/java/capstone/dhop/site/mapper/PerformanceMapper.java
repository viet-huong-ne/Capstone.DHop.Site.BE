package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import capstone.dhop.site.model.Performance;
import capstone.dhop.site.util.HibernateUtils;
import org.springframework.stereotype.Component;

@Component
public class PerformanceMapper {
    public static PerformanceResponse from(Performance performance) {
        if (performance == null) {
            return null;
        }

        return PerformanceResponse.builder()
                .id(performance.getId())
                .description(performance.getDescription())
                .images(HibernateUtils.safeGetSet(performance.getImages()))
                .videos(HibernateUtils.safeGetSet(performance.getVideos()))
                .status(
                        performance.getStatus() != null
                                ? performance.getStatus().getStatusName()
                                : null)
                .build();
    }
}
