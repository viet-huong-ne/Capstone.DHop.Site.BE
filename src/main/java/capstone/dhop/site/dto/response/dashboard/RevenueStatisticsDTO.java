package capstone.dhop.site.dto.response.dashboard;

import lombok.*;

import java.time.LocalDate;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RevenueStatisticsDTO {
    private Map<LocalDate, Double> dailyRevenue;
    private Double totalRevenue;
    private Double averageDailyRevenue;
}
