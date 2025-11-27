package capstone.dhop.site.dto.response.dashboard;

import lombok.*;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChoreographerDashboardResponse {
    private Long totalBookings;
    private Long totalCustomers;
    private Long totalSessions;
    private BigDecimal totalRevenue;
}
