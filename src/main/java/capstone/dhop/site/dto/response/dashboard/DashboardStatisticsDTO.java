package capstone.dhop.site.dto.response.dashboard;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DashboardStatisticsDTO {
    private Long totalUsers;
    private Long totalDancers;
    private Long totalChoreographers;
    private Long totalBookings;
    private Long activeBookings;
    private Long newUsersThisMonth;
    private Long bookingsThisMonth;
    private Double totalRevenue;

    // Additional statistics
    private Long activeUsers;
    private Long inactiveUsers;
    private Long activeUsersInPeriod;

    // Growth percentages
    private Double userGrowthPercent;
    private Double bookingGrowthPercent;
    private Double revenueGrowthPercent;
    private Double activeUsersGrowthPercent;

    // Ratios
    private Double bookingCompletionRate;
    private Double averageRevenuePerBooking;

    // Formatted values
    private String formattedTotalRevenue;
    private String formattedAverageRevenue;

    // Status breakdown
    private BookingStatusBreakdown bookingStatusBreakdown;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BookingStatusBreakdown {
        private Long pending;
        private Long active;
        private Long completed;
        private Long cancelled;
        private Long complain;
    }
}
