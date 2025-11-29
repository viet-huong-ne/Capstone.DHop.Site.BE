package capstone.dhop.site.dto.response.dashboard;

import java.math.BigDecimal;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChoreographerDashboardResponse {
    private Long totalBookings;
    private Long totalCustomers;
    private Long totalSessions;
    private BigDecimal totalRevenue;
    private Double totalTeachingHours;
}
