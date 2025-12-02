package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.dashboard.*;
import capstone.dhop.site.dto.response.statistics.UserStatisticResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface DashboardService {
    UserStatisticResponse getStatistics();

    Map<Integer, Long> feedbackByRating(LocalDate start, LocalDate end);

    Long totalTeachingHours(LocalDate start, LocalDate end, String status);

    List<ChartResponse> bookingsChart(LocalDate start, LocalDate end, String type);

    List<ChartResponse> revenueChart(LocalDate start, LocalDate end, String type);

    ChoreographerDashboardResponse dashboardSummary(
            LocalDate start, LocalDate end, String bookingStatus, String sessionStatus, String teachingHourStatus);
     DashboardStatisticsDTO getStatisticsAdmin();
    RevenueStatisticsDTO getRevenueStatistics(LocalDate startDate, LocalDate endDate);
    UserGrowthDTO getUserGrowth(int days);
}
