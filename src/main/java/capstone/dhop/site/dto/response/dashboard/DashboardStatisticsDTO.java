package capstone.dhop.site.dto.response.dashboard;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatisticsDTO {
    private Long totalUsers;
    private Long totalDancers;
    private Long totalBookings;
    private Long activeBookings;
    private Long newUsersThisMonth;
    private Long bookingsThisMonth;
    private Double totalRevenue;
}
