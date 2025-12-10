package capstone.dhop.site.controller;

import static capstone.dhop.site.constant.StatusConstant.Subscription.VIEW_STATISTICS;

import capstone.dhop.site.dto.response.dashboard.*;
import capstone.dhop.site.service.interfaces.DashboardService;
import capstone.dhop.site.service.interfaces.UserSubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Dashboard Controller")
@RequestMapping("/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;
    private final UserSubscriptionService userSubscriptionService;

    //    @GetMapping("")
    //    @PreAuthorize("hasRole('ADMIN')")
    //    @Operation(summary = "get thống kê cho hệ thống")
    //    ResponseEntity<UserStatisticResponse> getStatistics() {
    //        return ResponseEntity.ok(dashboardService.getStatistics());
    //    }

    @GetMapping("/choreographer")
    @Operation(
            summary = "Lấy thống kê tổng quan cho biên đạo",
            description =
                    "Trả về các metrics: bookings, customers, sessions, revenue, teaching hours và các breakdown chi tiết")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = ChoreographerDashboardResponse.class),
                                        examples =
                                                @ExampleObject(
                                                        name = "Example Response",
                                                        value =
                                                                """
                                                            {
                                                              "totalBookings": 150,
                                                              "totalCustomers": 45,
                                                              "totalSessions": 300,
                                                              "totalRevenue": 50000000,
                                                              "totalTeachingHours": 450.5,
                                                              "pendingBookings": 10,
                                                              "activeBookings": 25,
                                                              "completedBookings": 110,
                                                              "cancelledBookings": 5,
                                                              "rejectedBookings": 0,
                                                              "comparison": {
                                                                "previousPeriod": {
                                                                  "startDate": "2024-01-01",
                                                                  "endDate": "2024-01-31",
                                                                  "totalBookings": 130,
                                                                  "totalRevenue": 42000000,
                                                                  "totalCustomers": 40
                                                                },
                                                                "changes": {
                                                                  "bookingChange": {
                                                                    "value": 20,
                                                                    "percent": 15.38,
                                                                    "trend": "up"
                                                                  },
                                                                  "revenueChange": {
                                                                    "value": 8000000,
                                                                    "percent": 19.05,
                                                                    "trend": "up"
                                                                  },
                                                                  "customerChange": {
                                                                    "value": 5,
                                                                    "percent": 12.5,
                                                                    "trend": "up"
                                                                  }
                                                                }
                                                              },
                                                              "revenueMetrics": {
                                                                "totalRevenue": 50000000,
                                                                "averagePerBooking": 333333.33,
                                                                "averagePerSession": 166666.67,
                                                                "pendingRevenue": 5000000,
                                                                "availableBalance": 45000000,
                                                                "withdrawnAmount": 0
                                                              },
                                                              "customerMetrics": {
                                                                "newCustomers": 8,
                                                                "returningCustomers": 37,
                                                                "retentionRate": 82.22
                                                              },
                                                              "sessionMetrics": {
                                                                "completed": 280,
                                                                "cancelled": 15,
                                                                "noShow": 5,
                                                                "averageDuration": 1.51,
                                                                "completionRate": 93.33
                                                              },
                                                              "performanceMetrics": {
                                                                "averageRating": 4.5,
                                                                "totalFeedbacks": 88,
                                                                "responseTime": 0.0,
                                                                "acceptanceRate": 95.0,
                                                                "cancellationRate": 3.33
                                                              },
                                                              "period": {
                                                                "startDate": "2024-02-01",
                                                                "endDate": "2024-02-29",
                                                                "label": "01/02/2024 - 29/02/2024"
                                                              },
                                                              "formatted": {
                                                                "totalRevenue": "50,000,000 VND",
                                                                "averagePerBooking": "333,333 VND",
                                                                "averagePerSession": "166,667 VND",
                                                                "totalTeachingHours": "450.5 giờ",
                                                                "availableBalance": "45,000,000 VND"
                                                              }
                                                            }
                                                            """)))
            })
    ResponseEntity<ChoreographerDashboardResponse> getChoreographerDashboard(
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2024-02-01")
                    @RequestParam(required = false)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2024-02-29")
                    @RequestParam(required = false)
                    LocalDate endDate,
            @Parameter(description = "Lọc theo trạng thái booking", example = "BOOKING_COMPLETE")
                    @RequestParam(required = false)
                    String bookingStatus,
            @Parameter(description = "Lọc theo trạng thái session", example = "SESSION_SUSSECCFUL")
                    @RequestParam(required = false)
                    String sessionStatus,
            @Parameter(description = "Lọc theo trạng thái teaching hour", example = "SESSION_SUSSECCFUL")
                    @RequestParam(required = false)
                    String teachingHourStatus) {

        userSubscriptionService.requirePermission(VIEW_STATISTICS);
        return ResponseEntity.ok(dashboardService.dashboardSummary(
                startDate, endDate, bookingStatus, sessionStatus, teachingHourStatus));
    }

    @GetMapping("/dancer")
    @Operation(
            summary = "Lấy thống kê tổng quan cho nhóm nhảy",
            description = "Trả về các metrics: bookings, customers, revenue, performances và các breakdown chi tiết")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = DancerDashboardResponse.class),
                                        examples =
                                                @ExampleObject(
                                                        name = "Example Response",
                                                        value =
                                                                """
                                                            {
                                                              "totalBookings": 120,
                                                              "totalCustomers": 35,
                                                              "totalRevenue": 40000000,
                                                              "totalPerformances": 100,
                                                              "pendingBookings": 8,
                                                              "activeBookings": 12,
                                                              "completedBookings": 100,
                                                              "cancelledBookings": 0,
                                                              "rejectedBookings": 0,
                                                              "comparison": {
                                                                "previousPeriod": {
                                                                  "startDate": "2024-01-01",
                                                                  "endDate": "2024-01-31",
                                                                  "totalBookings": 100,
                                                                  "totalRevenue": 35000000,
                                                                  "totalCustomers": 30
                                                                },
                                                                "changes": {
                                                                  "bookingChange": {
                                                                    "value": 20,
                                                                    "percent": 20.0,
                                                                    "trend": "up"
                                                                  },
                                                                  "revenueChange": {
                                                                    "value": 5000000,
                                                                    "percent": 14.29,
                                                                    "trend": "up"
                                                                  },
                                                                  "customerChange": {
                                                                    "value": 5,
                                                                    "percent": 16.67,
                                                                    "trend": "up"
                                                                  }
                                                                }
                                                              },
                                                              "revenueMetrics": {
                                                                "totalRevenue": 40000000,
                                                                "averagePerBooking": 400000.0,
                                                                "pendingRevenue": 0,
                                                                "availableBalance": 40000000,
                                                                "withdrawnAmount": 0
                                                              },
                                                              "customerMetrics": {
                                                                "newCustomers": 10,
                                                                "returningCustomers": 25,
                                                                "retentionRate": 83.33
                                                              },
                                                              "performanceMetrics": {
                                                                "averageRating": 4.6,
                                                                "totalFeedbacks": 75,
                                                                "responseTime": 0.0,
                                                                "acceptanceRate": 93.33,
                                                                "cancellationRate": 0.0,
                                                                "totalPerformances": 100,
                                                                "performanceCompletionRate": 83.33
                                                              },
                                                              "period": {
                                                                "startDate": "2024-02-01",
                                                                "endDate": "2024-02-29",
                                                                "label": "01/02/2024 - 29/02/2024"
                                                              },
                                                              "formatted": {
                                                                "totalRevenue": "40,000,000 VND",
                                                                "averagePerBooking": "400,000 VND",
                                                                "availableBalance": "40,000,000 VND"
                                                              }
                                                            }
                                                            """)))
            })
    @PreAuthorize("hasRole('DANCER')")
    ResponseEntity<DancerDashboardResponse> getDancerDashboard(
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2024-02-01")
                    @RequestParam(required = false)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2024-02-29")
                    @RequestParam(required = false)
                    LocalDate endDate,
            @Parameter(description = "Lọc theo trạng thái booking", example = "BOOKING_COMPLETE")
                    @RequestParam(required = false)
                    String bookingStatus) {
        userSubscriptionService.requirePermission(VIEW_STATISTICS);
        return ResponseEntity.ok(dashboardService.dashboardSummaryDancer(startDate, endDate, bookingStatus));
    }

    @GetMapping("/dancer/feedback/count")
    @Operation(
            summary = "Lấy thống kê feedback theo rating cho nhóm nhảy",
            description = "Trả về số lượng feedback theo từng mức rating (1-5 sao) và các metrics liên quan")
    @PreAuthorize("hasRole('DANCER')")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = FeedbackByRatingResponse.class)))
            })
    public ResponseEntity<FeedbackByRatingResponse> countFeedbackDancer(
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2024-02-01")
                    @RequestParam(required = false)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2024-02-29")
                    @RequestParam(required = false)
                    LocalDate endDate) {
        userSubscriptionService.requirePermission(VIEW_STATISTICS);
        return ResponseEntity.ok(dashboardService.feedbackByRatingDancer(startDate, endDate));
    }

    @GetMapping("/dancer/revenue-chart")
    @Operation(
            summary = "Lấy biểu đồ doanh thu theo thời gian cho nhóm nhảy",
            description = "Trả về danh sách doanh thu theo từng ngày hoặc tháng")
    @PreAuthorize("hasRole('DANCER')")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = ChartResponse.class)))
            })
    public ResponseEntity<List<ChartResponse>> revenueChartDancer(
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2024-02-01")
                    @RequestParam(required = false)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2024-02-29")
                    @RequestParam(required = false)
                    LocalDate endDate,
            @Parameter(description = "Loại biểu đồ: 'day' (theo ngày) hoặc 'month' (theo tháng)", example = "day")
                    @RequestParam(required = false)
                    String type) {
        userSubscriptionService.requirePermission(VIEW_STATISTICS);
        return ResponseEntity.ok(dashboardService.revenueChartDancer(startDate, endDate, type));
    }

    @GetMapping("/dancer/booking-chart")
    @Operation(
            summary = "Lấy biểu đồ số lượng booking theo thời gian cho nhóm nhảy",
            description = "Trả về danh sách số lượng booking theo từng ngày hoặc tháng")
    @PreAuthorize("hasRole('DANCER')")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = ChartResponse.class)))
            })
    public ResponseEntity<List<ChartResponse>> bookingChartDancer(
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2024-02-01")
                    @RequestParam(required = false)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2024-02-29")
                    @RequestParam(required = false)
                    LocalDate endDate,
            @Parameter(description = "Loại biểu đồ: 'day' (theo ngày) hoặc 'month' (theo tháng)", example = "day")
                    @RequestParam(required = false)
                    String type) {
        userSubscriptionService.requirePermission(VIEW_STATISTICS);
        return ResponseEntity.ok(dashboardService.bookingsChartDancer(startDate, endDate, type));
    }

    @GetMapping("/choreographer/feedback/count")
    @Operation(
            summary = "Lấy thống kê feedback theo rating",
            description = "Trả về số lượng feedback theo từng mức rating (1-5 sao) và các metrics liên quan")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = FeedbackByRatingResponse.class),
                                        examples =
                                                @ExampleObject(
                                                        name = "Example Response",
                                                        value =
                                                                """
                                                            {
                                                              "ratingCount": {
                                                                "1": 5,
                                                                "2": 3,
                                                                "3": 10,
                                                                "4": 20,
                                                                "5": 50
                                                              },
                                                              "summary": {
                                                                "totalFeedbacks": 88,
                                                                "averageRating": 4.25,
                                                                "highestRating": 5,
                                                                "lowestRating": 1
                                                              },
                                                              "percentages": {
                                                                "1": 5.68,
                                                                "2": 3.41,
                                                                "3": 11.36,
                                                                "4": 22.73,
                                                                "5": 56.82
                                                              },
                                                              "formattedAverageRating": "4.25 ⭐",
                                                              "ratingDistribution": "5⭐: 56.82%, 4⭐: 22.73%, 3⭐: 11.36%, 2⭐: 3.41%, 1⭐: 5.68%",
                                                              "trend": {
                                                                "previousPeriod": {
                                                                  "averageRating": 4.1,
                                                                  "totalFeedbacks": 75
                                                                },
                                                                "change": {
                                                                  "ratingChange": 0.15,
                                                                  "feedbackChange": 13,
                                                                  "trend": "up"
                                                                }
                                                              }
                                                            }
                                                            """)))
            })
    public ResponseEntity<FeedbackByRatingResponse> countFeedback(
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2024-02-01")
                    @RequestParam(required = false)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2024-02-29")
                    @RequestParam(required = false)
                    LocalDate endDate) {
        userSubscriptionService.requirePermission(VIEW_STATISTICS);
        return ResponseEntity.ok(dashboardService.feedbackByRating(startDate, endDate));
    }

    @GetMapping("/choreographer/revenue-chart")
    @Operation(
            summary = "Lấy biểu đồ doanh thu theo thời gian",
            description = "Trả về danh sách doanh thu theo từng ngày hoặc tháng")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = ChartResponse.class),
                                        examples =
                                                @ExampleObject(
                                                        name = "Example Response",
                                                        value =
                                                                """
                                                            [
                                                              {
                                                                "date": "2024-02-01",
                                                                "value": 1500000,
                                                                "dateLabel": "01/02/2024",
                                                                "formattedValue": "1.5M",
                                                                "valueLabel": "1,500,000 VND",
                                                                "dayOfWeek": "THURSDAY",
                                                                "weekOfYear": 5,
                                                                "month": 2,
                                                                "year": 2024
                                                              },
                                                              {
                                                                "date": "2024-02-02",
                                                                "value": 2000000,
                                                                "dateLabel": "02/02/2024",
                                                                "formattedValue": "2M",
                                                                "valueLabel": "2,000,000 VND",
                                                                "dayOfWeek": "FRIDAY",
                                                                "weekOfYear": 5,
                                                                "month": 2,
                                                                "year": 2024
                                                              }
                                                            ]
                                                            """)))
            })
    public ResponseEntity<List<ChartResponse>> revenueChart(
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2024-02-01")
                    @RequestParam(required = false)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2024-02-29")
                    @RequestParam(required = false)
                    LocalDate endDate,
            @Parameter(description = "Loại biểu đồ: 'day' (theo ngày) hoặc 'month' (theo tháng)", example = "day")
                    @RequestParam(required = false)
                    String type) {
        userSubscriptionService.requirePermission(VIEW_STATISTICS);
        return ResponseEntity.ok(dashboardService.revenueChart(startDate, endDate, type));
    }

    @GetMapping("/choreographer/booking-chart")
    @Operation(
            summary = "Lấy biểu đồ số lượng booking theo thời gian",
            description = "Trả về danh sách số lượng booking theo từng ngày hoặc tháng")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = ChartResponse.class),
                                        examples =
                                                @ExampleObject(
                                                        name = "Example Response",
                                                        value =
                                                                """
                                                            [
                                                              {
                                                                "date": "2024-02-01",
                                                                "value": 5,
                                                                "dateLabel": "01/02/2024",
                                                                "formattedValue": "5",
                                                                "valueLabel": "5 bookings",
                                                                "dayOfWeek": "THURSDAY",
                                                                "weekOfYear": 5,
                                                                "month": 2,
                                                                "year": 2024
                                                              },
                                                              {
                                                                "date": "2024-02-02",
                                                                "value": 8,
                                                                "dateLabel": "02/02/2024",
                                                                "formattedValue": "8",
                                                                "valueLabel": "8 bookings",
                                                                "dayOfWeek": "FRIDAY",
                                                                "weekOfYear": 5,
                                                                "month": 2,
                                                                "year": 2024
                                                              }
                                                            ]
                                                            """)))
            })
    public ResponseEntity<List<ChartResponse>> bookingChart(
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2024-02-01")
                    @RequestParam(required = false)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2024-02-29")
                    @RequestParam(required = false)
                    LocalDate endDate,
            @Parameter(description = "Loại biểu đồ: 'day' (theo ngày) hoặc 'month' (theo tháng)", example = "day")
                    @RequestParam(required = false)
                    String type) {
        userSubscriptionService.requirePermission(VIEW_STATISTICS);
        return ResponseEntity.ok(dashboardService.bookingsChart(startDate, endDate, type));
    }

    //
    //    @GetMapping("/statistics/users")
    //    public ResponseEntity<ApiResponse<UserStatisticsDTO>> getUserStatistics(
    //            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime
    // startDate,
    //            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime
    // endDate) {
    //
    //        UserStatisticsDTO statistics = adminService.getUserStatistics(startDate, endDate);
    //        return ResponseEntity.ok(ApiResponse.success(statistics));
    //    }
    //
    //    @GetMapping("/statistics/bookings")
    //    public ResponseEntity<ApiResponse<BookingStatisticsDTO>> getBookingStatistics(
    //            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime
    // startDate,
    //            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime
    // endDate,
    //            @RequestParam(defaultValue = "DAILY") String groupBy) {
    //
    //        BookingStatisticsDTO statistics = adminService.getBookingStatistics(startDate, endDate, groupBy);
    //        return ResponseEntity.ok(ApiResponse.success(statistics));
    //    }
    @GetMapping("/statistics/overview")
    @Operation(
            summary = "Lấy thống kê tổng quan cho Admin",
            description = "Trả về các metrics tổng quan của hệ thống: users, bookings, revenue, growth rates")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = DashboardStatisticsDTO.class),
                                        examples =
                                                @ExampleObject(
                                                        name = "Example Response",
                                                        value =
                                                                """
                                                            {
                                                              "totalUsers": 1000,
                                                              "totalDancers": 200,
                                                              "totalChoreographers": 150,
                                                              "totalBookings": 5000,
                                                              "activeBookings": 4500,
                                                              "newUsersThisMonth": 50,
                                                              "bookingsThisMonth": 500,
                                                              "totalRevenue": 500000000.0,
                                                              "activeUsers": 850,
                                                              "inactiveUsers": 150,
                                                              "userGrowthPercent": 12.5,
                                                              "bookingGrowthPercent": 15.3,
                                                              "revenueGrowthPercent": 20.0,
                                                              "bookingCompletionRate": 90.0,
                                                              "averageRevenuePerBooking": 111111.11,
                                                              "formattedTotalRevenue": "500,000,000 VND",
                                                              "formattedAverageRevenue": "111,111 VND",
                                                              "bookingStatusBreakdown": {
                                                                "pending": 200,
                                                                "active": 300,
                                                                "completed": 4500,
                                                                "cancelled": 0
                                                              }
                                                            }
                                                            """)))
            })
    public ResponseEntity<DashboardStatisticsDTO> getDashboardStatistics() {
        return ResponseEntity.ok(dashboardService.getStatisticsAdmin());
    }

    @GetMapping("/statistics/revenue")
    @Operation(
            summary = "Lấy thống kê doanh thu chi tiết",
            description = "Trả về thống kê doanh thu theo từng ngày trong khoảng thời gian")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = RevenueStatisticsDTO.class),
                                        examples =
                                                @ExampleObject(
                                                        name = "Example Response",
                                                        value =
                                                                """
                                                            {
                                                              "dailyRevenue": {
                                                                "2024-02-01": 5000000.0,
                                                                "2024-02-02": 6000000.0,
                                                                "2024-02-03": 4500000.0
                                                              },
                                                              "totalRevenue": 15500000.0,
                                                              "averageDailyRevenue": 5166666.67,
                                                              "minDailyRevenue": 4500000.0,
                                                              "maxDailyRevenue": 6000000.0,
                                                              "bestRevenueDate": "2024-02-02",
                                                              "worstRevenueDate": "2024-02-03",
                                                              "revenueTrend": 500000.0,
                                                              "trendDirection": "up",
                                                              "formattedTotalRevenue": "15,500,000 VND",
                                                              "formattedAverageRevenue": "5,166,667 VND",
                                                              "formattedMinRevenue": "4,500,000 VND",
                                                              "formattedMaxRevenue": "6,000,000 VND",
                                                              "startDate": "2024-02-01",
                                                              "endDate": "2024-02-03",
                                                              "totalDays": 3
                                                            }
                                                            """)))
            })
    public ResponseEntity<RevenueStatisticsDTO> getRevenueStatistics(
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2024-02-01", required = true)
                    @RequestParam
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2024-02-29", required = true)
                    @RequestParam
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate endDate) {
        return ResponseEntity.ok(dashboardService.getRevenueStatistics(startDate, endDate));
    }

    @GetMapping("/statistic/user-growth")
    @Operation(
            summary = "Lấy thống kê tăng trưởng người dùng",
            description = "Trả về số lượng user mới theo từng ngày trong N ngày gần nhất")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = UserGrowthDTO.class),
                                        examples =
                                                @ExampleObject(
                                                        name = "Example Response",
                                                        value =
                                                                """
                                                            {
                                                              "dailyGrowth": {
                                                                "2024-02-01": 5,
                                                                "2024-02-02": 8,
                                                                "2024-02-03": 3
                                                              },
                                                              "totalNewUsers": 16,
                                                              "averageDailyGrowth": 5.33,
                                                              "maxDailyGrowth": 8,
                                                              "minDailyGrowth": 3,
                                                              "peakGrowthDate": "2024-02-02",
                                                              "lowestGrowthDate": "2024-02-03",
                                                              "growthRate": 15.5,
                                                              "growthTrend": "up",
                                                              "formattedAverageGrowth": "5.33 users/day",
                                                              "days": 30,
                                                              "startDate": "2024-01-02",
                                                              "endDate": "2024-02-01"
                                                            }
                                                            """)))
            })
    public ResponseEntity<UserGrowthDTO> getUserGrowth(
            @Parameter(description = "Số ngày cần thống kê (mặc định: 30)", example = "30")
                    @RequestParam(defaultValue = "30")
                    int days) {
        return ResponseEntity.ok(dashboardService.getUserGrowth(days));
    }

    @GetMapping("/statistics/by-week")
    @Operation(
            summary = "Lấy thống kê theo tuần",
            description = "Trả về thống kê theo tuần. weekOffset: 0 = tuần này, -1 = tuần trước, 1 = tuần sau")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = DashboardStatisticsDTO.class)))
            })
    public ResponseEntity<DashboardStatisticsDTO> getStatisticsByWeek(
            @Parameter(description = "Offset tuần: 0 = tuần này, -1 = tuần trước, 1 = tuần sau", example = "0")
                    @RequestParam(defaultValue = "0")
                    int weekOffset) {
        return ResponseEntity.ok(dashboardService.getStatisticsByWeek(weekOffset));
    }

    @GetMapping("/statistics/by-month")
    @Operation(
            summary = "Lấy thống kê theo tháng",
            description = "Trả về thống kê theo tháng. monthOffset: 0 = tháng này, -1 = tháng trước, 1 = tháng sau")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = DashboardStatisticsDTO.class)))
            })
    public ResponseEntity<DashboardStatisticsDTO> getStatisticsByMonth(
            @Parameter(description = "Offset tháng: 0 = tháng này, -1 = tháng trước, 1 = tháng sau", example = "0")
                    @RequestParam(defaultValue = "0")
                    int monthOffset) {
        return ResponseEntity.ok(dashboardService.getStatisticsByMonth(monthOffset));
    }

    @GetMapping("/statistics/by-year")
    @Operation(
            summary = "Lấy thống kê theo năm",
            description = "Trả về thống kê theo năm. yearOffset: 0 = năm nay, -1 = năm trước, 1 = năm sau")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Thành công",
                        content =
                                @Content(
                                        mediaType = "application/json",
                                        schema = @Schema(implementation = DashboardStatisticsDTO.class)))
            })
    public ResponseEntity<DashboardStatisticsDTO> getStatisticsByYear(
            @Parameter(description = "Offset năm: 0 = năm nay, -1 = năm trước, 1 = năm sau", example = "0")
                    @RequestParam(defaultValue = "0")
                    int yearOffset) {
        return ResponseEntity.ok(dashboardService.getStatisticsByYear(yearOffset));
    }
}
