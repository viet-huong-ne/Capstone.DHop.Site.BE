package capstone.dhop.site.dto.response.dashboard;

import java.time.LocalDate;
import java.util.Map;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserGrowthDTO {
    private Map<LocalDate, Long> dailyGrowth;
    private Long totalNewUsers;

    // Additional metrics
    private Double averageDailyGrowth;
    private Long maxDailyGrowth;
    private Long minDailyGrowth;
    private LocalDate peakGrowthDate;
    private LocalDate lowestGrowthDate;

    // Growth rate
    private Double growthRate;
    private String growthTrend; // "increasing", "decreasing", "stable"

    // Formatted values
    private String formattedAverageGrowth;

    // Period info
    private Integer days;
    private LocalDate startDate;
    private LocalDate endDate;
}
