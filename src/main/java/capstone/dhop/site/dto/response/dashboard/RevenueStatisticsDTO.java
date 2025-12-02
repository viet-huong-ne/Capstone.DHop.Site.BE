package capstone.dhop.site.dto.response.dashboard;

import java.time.LocalDate;
import java.util.Map;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RevenueStatisticsDTO {
    private Map<LocalDate, Double> dailyRevenue;
    private Double totalRevenue;
    private Double averageDailyRevenue;

    // Additional insights
    private Double minDailyRevenue;
    private Double maxDailyRevenue;
    private LocalDate bestRevenueDate;
    private LocalDate worstRevenueDate;

    // Trends
    private Double revenueTrend;
    private String trendDirection; // "up", "down", "stable"

    // Formatted values
    private String formattedTotalRevenue;
    private String formattedAverageRevenue;
    private String formattedMinRevenue;
    private String formattedMaxRevenue;

    // Period info
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalDays;
}
