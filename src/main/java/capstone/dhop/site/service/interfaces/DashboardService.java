package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.dashboard.*;
import capstone.dhop.site.dto.response.statistics.UserStatisticResponse;
import java.time.LocalDate;
import java.util.List;

public interface DashboardService {
    UserStatisticResponse getStatistics();

    FeedbackByRatingResponse feedbackByRating(LocalDate start, LocalDate end);

    FeedbackByRatingResponse feedbackByRatingDancer(LocalDate start, LocalDate end);

    Long totalTeachingHours(LocalDate start, LocalDate end, String status);

    List<ChartResponse> bookingsChart(LocalDate start, LocalDate end, String type);

    List<ChartResponse> bookingsChartDancer(LocalDate start, LocalDate end, String type);

    List<ChartResponse> revenueChart(LocalDate start, LocalDate end, String type);

    List<ChartResponse> revenueChartDancer(LocalDate start, LocalDate end, String type);

    ChoreographerDashboardResponse dashboardSummary(
            LocalDate start, LocalDate end, String bookingStatus, String sessionStatus, String teachingHourStatus);

    DancerDashboardResponse dashboardSummaryDancer(LocalDate start, LocalDate end, String bookingStatus);

    DashboardStatisticsDTO getStatisticsAdmin();

    RevenueStatisticsDTO getRevenueStatistics(LocalDate startDate, LocalDate endDate, Integer offset);

    UserGrowthDTO getUserGrowth(int days);

    DashboardStatisticsDTO getStatisticsByWeek(int weekOffset); // 0 = tuần này, -1 = tuần trước

    DashboardStatisticsDTO getStatisticsByMonth(int monthOffset); // 0 = tháng này, -1 = tháng trước

    DashboardStatisticsDTO getStatisticsByYear(int yearOffset); // 0 = năm nay, -1 = năm trước
}
