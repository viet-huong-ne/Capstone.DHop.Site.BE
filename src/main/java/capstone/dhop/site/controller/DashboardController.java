package capstone.dhop.site.controller;

import capstone.dhop.site.dto.response.dashboard.ChartResponse;
import capstone.dhop.site.dto.response.dashboard.ChoreographerDashboardResponse;
import capstone.dhop.site.dto.response.statistics.UserStatisticResponse;
import capstone.dhop.site.service.interfaces.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "Dashboard Controller")
@RequestMapping("/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping("")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "get thống kê cho hệ thống")
    ResponseEntity<UserStatisticResponse> getStatistics() {
        return ResponseEntity.ok(dashboardService.getStatistics());
    }

    @GetMapping("/choreographer")
    @Operation(summary = "get thống kê cho biên đạo")
    ResponseEntity<ChoreographerDashboardResponse> getChoreographerDashboard(
            @Parameter(description = "yyyy-MM-dd")
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) String bookingStatus,
            @RequestParam(required = false) String sessionStatus,
            @RequestParam(required = false) String teachingHourStatus

    ) {
        return ResponseEntity.ok(dashboardService.dashboardSummary(startDate, endDate, bookingStatus, sessionStatus, teachingHourStatus  ));
    }

//    @GetMapping("/choreographer/teaching-hours")
//    @Operation(summary = "get tổng số thời gian tập")
//    public ResponseEntity<Long> getTotalTeachingHours(
//            @RequestParam(required = false) LocalDate startDate,
//            @RequestParam(required = false) LocalDate endDate,
//            @RequestParam(required = false) String status
//    ) {
//        return ResponseEntity.ok(dashboardService.totalTeachingHours(startDate, endDate, status));
//    }

    @GetMapping("/choreographer/feedback/count")
    @Operation(summary = "get số feed back theo *")
    public ResponseEntity<Map<Integer, Long>> countFeedback(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate
    ) {
        return ResponseEntity.ok(dashboardService.feedbackByRating(startDate, endDate));
    }

    @GetMapping("/choreographer/revenue-chart")
    @Operation(summary = "get doanh thu theo từng ngày")
    public ResponseEntity<List<ChartResponse>> revenueChart(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) String type) {
        return ResponseEntity.ok(dashboardService.revenueChart(startDate, endDate, type));
    }

    @GetMapping("/choreographer/booking-chart")
    @Operation(summary = "get booking theo từng ngày")
    public ResponseEntity<List<ChartResponse>> bookingChart(
            @Parameter(description = "yyyy-MM-dd")
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @Parameter(description = "Loại biểu đồ: 'day' hoặc 'month'") @RequestParam(required = false) String type) {

        return ResponseEntity.ok(dashboardService.bookingsChart(startDate, endDate, type));
    }
}
