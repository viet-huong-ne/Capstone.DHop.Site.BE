package capstone.dhop.site.dto.response.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DancerDashboardResponse {
    // Summary cards
    private Long totalBookings;
    private Long totalCustomers;
    private BigDecimal totalRevenue;
    private Long totalPerformances; // Số buổi biểu diễn đã hoàn thành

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

    // Performance metrics
    private PerformanceMetrics performanceMetrics;

    // Dance crews frequency (tần suất các dance crews được làm việc)
    private DanceCrewsFrequency danceCrewsFrequency;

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
    public static class PerformanceMetrics {
        private Double averageRating;
        private Long totalFeedbacks;
        private Double responseTime; // hours
        private Double acceptanceRate;
        private Double cancellationRate;
        private Long totalPerformances;
        private Double performanceCompletionRate;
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
    public static class DanceCrewsFrequency {
        private List<DanceCrewFrequencyItem> topCrews; // Top dance crews được làm việc nhiều nhất
        private Long totalCrewsUsed; // Tổng số dance crews đã được sử dụng
        private Long totalCrewAssignments; // Tổng số lần assign crew vào booking

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class DanceCrewFrequencyItem {
            private Long dancerId;
            private String dancerName;
            private String danceCrewName;
            private Long bookingCount; // Số lần được assign vào booking
            private Long completedBookings; // Số booking đã hoàn thành
            private Double completionRate; // Tỷ lệ hoàn thành
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FormattedValues {
        private String totalRevenue;
        private String averagePerBooking;
        private String availableBalance;
    }
}
