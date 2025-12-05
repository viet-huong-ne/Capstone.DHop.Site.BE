package capstone.dhop.site.dto.response.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChoreographerDashboardResponse {
    // Summary cards
    private Long totalBookings;
    private Long totalCustomers;
    private Long totalSessions;
    private BigDecimal totalRevenue;
    private Double totalTeachingHours;

    // Booking breakdown by status
    private Long pendingBookings;
    private Long activeBookings;
    private Long completedBookings;
    private Long cancelledBookings;
    private Long rejectedBookings;
    private Long complainBookings; // Số booking đang có khiếu nại

    // Comparison metrics (so với kỳ trước)
    private ComparisonMetrics comparison;

    // Revenue metrics
    private RevenueMetrics revenueMetrics;

    // Customer metrics
    private CustomerMetrics customerMetrics;

    // Session metrics
    private SessionMetrics sessionMetrics;

    // Performance metrics
    private PerformanceMetrics performanceMetrics;

    // Period info
    private PeriodInfo period;

    // Formatted values for display
    private FormattedValues formatted;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ComparisonMetrics {
        private PreviousPeriod previousPeriod;
        private Changes changes;

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class PreviousPeriod {
            private LocalDate startDate;
            private LocalDate endDate;
            private Long totalBookings;
            private BigDecimal totalRevenue;
            private Long totalCustomers;
        }

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class Changes {
            private ChangeMetric bookingChange;
            private ChangeMetric revenueChange;
            private ChangeMetric customerChange;

            @Data
            @Builder
            @AllArgsConstructor
            @NoArgsConstructor
            public static class ChangeMetric {
                private Number value;
                private Double percent;
                private String trend; // "up", "down", "stable"
            }
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RevenueMetrics {
        private BigDecimal totalRevenue;
        private BigDecimal averagePerBooking;
        private BigDecimal averagePerSession;
        private BigDecimal pendingRevenue;
        private BigDecimal availableBalance;
        private BigDecimal withdrawnAmount;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomerMetrics {
        private Long newCustomers;
        private Long returningCustomers;
        private Double retentionRate;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SessionMetrics {
        private Long completed;
        private Long cancelled;
        private Long noShow;
        private Double averageDuration;
        private Double completionRate;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PerformanceMetrics {
        private Double averageRating;
        private Long totalFeedbacks;
        private Double responseTime; // hours
        private Double acceptanceRate;
        private Double cancellationRate;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PeriodInfo {
        private LocalDate startDate;
        private LocalDate endDate;
        private String label;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FormattedValues {
        private String totalRevenue;
        private String averagePerBooking;
        private String averagePerSession;
        private String totalTeachingHours;
        private String availableBalance;
    }
}
