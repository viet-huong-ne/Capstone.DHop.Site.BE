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

/**
 * Controller quản lý Dashboard và thống kê.
 *
 * <h3>Mục đích:</h3>
 * <p>
 * Cung cấp các API để lấy thống kê và metrics cho:
 * </p>
 * <ul>
 *   <li><b>Provider (DANCER/CHOREOGRAPHER):</b> Xem thống kê về bookings, customers, revenue, performance của mình</li>
 *   <li><b>Admin/Staff:</b> Xem thống kê tổng quan của toàn hệ thống</li>
 * </ul>
 *
 * <h3>Yêu cầu quyền:</h3>
 * <ul>
 *   <li>Provider cần có subscription với quyền <code>VIEW_STATISTICS</code> để xem dashboard</li>
 *   <li>Admin/Staff có thể xem thống kê hệ thống mà không cần subscription</li>
 * </ul>
 *
 * <h3>Luồng sử dụng:</h3>
 * <ol>
 *   <li>Provider đăng nhập và truy cập dashboard của mình</li>
 *   <li>Chọn khoảng thời gian (startDate, endDate) để xem thống kê</li>
 *   <li>Filter theo trạng thái booking/session nếu cần</li>
 *   <li>Xem các biểu đồ (charts) để phân tích xu hướng</li>
 * </ol>
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Dashboard Controller", description = "API quản lý dashboard và thống kê cho Provider và Admin")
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
            summary = "Lấy thống kê tổng quan cho biên đạo viên",
            description =
                    """
            **Roles:** CHOREOGRAPHER (Biên đạo viên)

            **Yêu cầu:** Cần có subscription với quyền `VIEW_STATISTICS`

            Biên đạo viên xem thống kê tổng quan về hoạt động giảng dạy của mình trong khoảng thời gian được chọn.

            **Query Parameters:**
            - `startDate`: Ngày bắt đầu (yyyy-MM-dd, optional) - Nếu không có, mặc định lấy từ đầu tháng hiện tại
            - `endDate`: Ngày kết thúc (yyyy-MM-dd, optional) - Nếu không có, mặc định lấy đến hôm nay
            - `bookingStatus`: Filter theo trạng thái booking (optional)
              - `BOOKING_PENDING`: Booking đang chờ accept/reject
              - `BOOKING_ACCEPTED`: Đã accept, chờ thanh toán
              - `BOOKING_ACTIVATE`: Đang thực hiện
              - `BOOKING_COMPLETED`: Đã hoàn thành
              - `BOOKING_CANCELLED`: Đã hủy
            - `sessionStatus`: Filter theo trạng thái session (optional)
              - `SESSION_NOT_STARTED`: Chưa bắt đầu
              - `SESSION_SUSSECCFUL`: Đã hoàn thành thành công
              - `SESSION_CANCELLED`: Đã hủy
              - `SESSION_NO_SHOW`: Không đến
            - `teachingHourStatus`: Filter theo trạng thái giờ dạy (optional) - Tương tự sessionStatus

            **Response bao gồm:**
            - **Tổng quan:** totalBookings, totalCustomers, totalSessions, totalRevenue, totalTeachingHours
            - **Breakdown theo trạng thái:** pendingBookings, activeBookings, completedBookings, cancelledBookings, rejectedBookings
            - **So sánh với kỳ trước:** comparison với previousPeriod (tự động tính kỳ trước tương ứng)
              - bookingChange, revenueChange, customerChange với trend (up/down) và phần trăm thay đổi
            - **Revenue Metrics:** totalRevenue, averagePerBooking, averagePerSession, pendingRevenue, availableBalance, withdrawnAmount
            - **Customer Metrics:** newCustomers, returningCustomers, retentionRate
            - **Session Metrics:** completed, cancelled, noShow, averageDuration, completionRate
            - **Performance Metrics:** averageRating, totalFeedbacks, responseTime, acceptanceRate, cancellationRate
            - **Period:** startDate, endDate, label (định dạng dễ đọc)
            - **Formatted:** Các giá trị đã được format (VND, giờ, etc.) để hiển thị trực tiếp

            **Mục đích:**
            - Xem tổng quan hiệu suất giảng dạy trong khoảng thời gian
            - So sánh với kỳ trước để đánh giá tăng trưởng
            - Phân tích doanh thu, khách hàng, và đánh giá
            - Theo dõi tỷ lệ hoàn thành session và acceptance rate

            **Lưu ý:**
            - Nếu không có startDate/endDate, hệ thống sẽ tự động lấy tháng hiện tại
            - Comparison period được tính tự động dựa trên period hiện tại (ví dụ: tháng này vs tháng trước)
            - Tất cả giá trị revenue đều tính bằng VND
            - totalRevenue, pendingRevenue, averagePerBooking/averagePerSession đều dựa trên **tiền công thực nhận** (net = customerPrice - platformFee), **không phải** tổng tiền customer thanh toán
            - Giải thích chi tiết cho FE:
              - `totalRevenue`: Tổng tiền công đã vào ví biên đạo (DEPOSIT gắn với booking COMPLETE)
              - `pendingRevenue`: Tiền công của các booking COMPLETE nhưng chưa vào ví (net = customerPrice - platformFee)
              - `averagePerBooking`/`averagePerSession`: Trung bình theo tiền công thực nhận (net)
            """)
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
                                                                  "startDate": "2025-01-01",
                                                                  "endDate": "2025-01-31",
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
                                                                "startDate": "2025-02-01",
                                                                "endDate": "2025-02-28",
                                                                "label": "01-02-2025 - 28-02-2025"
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
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2025-02-01")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2025-02-28")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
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
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy)

            **Yêu cầu:** Cần có subscription với quyền `VIEW_STATISTICS`

            Nhóm nhảy xem thống kê tổng quan về hoạt động biểu diễn của mình trong khoảng thời gian được chọn.

            **Query Parameters:**
            - `startDate`: Ngày bắt đầu (yyyy-MM-dd, optional) - Nếu không có, mặc định lấy từ đầu tháng hiện tại
            - `endDate`: Ngày kết thúc (yyyy-MM-dd, optional) - Nếu không có, mặc định lấy đến hôm nay
            - `bookingStatus`: Filter theo trạng thái booking (optional)
              - `BOOKING_PENDING`: Booking đang chờ accept/reject
              - `BOOKING_ACCEPTED`: Đã accept, chờ thanh toán
              - `BOOKING_ACTIVATE`: Đang thực hiện
              - `BOOKING_COMPLETED`: Đã hoàn thành
              - `BOOKING_CANCELLED`: Đã hủy

            **Response bao gồm:**
            - **Tổng quan:** totalBookings, totalCustomers, totalRevenue, totalPerformances
            - **Breakdown theo trạng thái:** pendingBookings, activeBookings, completedBookings, cancelledBookings, rejectedBookings
            - **So sánh với kỳ trước:** comparison với previousPeriod
              - bookingChange, revenueChange, customerChange với trend (up/down) và phần trăm thay đổi
            - **Revenue Metrics:** totalRevenue, averagePerBooking, pendingRevenue, availableBalance, withdrawnAmount
            - **Customer Metrics:** newCustomers, returningCustomers, retentionRate
            - **Performance Metrics:** averageRating, totalFeedbacks, responseTime, acceptanceRate, cancellationRate, totalPerformances, performanceCompletionRate
            - **Period:** startDate, endDate, label
            - **Formatted:** Các giá trị đã được format (VND) để hiển thị trực tiếp

            **Mục đích:**
            - Xem tổng quan hiệu suất biểu diễn trong khoảng thời gian
            - So sánh với kỳ trước để đánh giá tăng trưởng
            - Phân tích doanh thu và khách hàng
            - Theo dõi số lượng performances và tỷ lệ hoàn thành

            **Lưu ý:**
            - totalPerformances: Tổng số lần biểu diễn đã hoàn thành
            - performanceCompletionRate: Tỷ lệ hoàn thành performance (completed / total bookings)
            - Tất cả giá trị revenue đều tính bằng VND
            - totalRevenue, pendingRevenue, averagePerBooking đều dựa trên **tiền công thực nhận** (net = customerPrice - platformFee), **không phải** tổng tiền customer thanh toán
            - Giải thích chi tiết cho FE:
              - `totalRevenue`: Tổng tiền công đã vào ví dancer (DEPOSIT gắn với booking COMPLETE)
              - `pendingRevenue`: Tiền công của các booking COMPLETE nhưng chưa vào ví (net = customerPrice - platformFee)
              - `averagePerBooking`: Trung bình theo tiền công thực nhận (net)
            """)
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
                                                                  "startDate": "2025-01-01",
                                                                  "endDate": "2025-01-31",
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
                                                                "startDate": "2025-02-01",
                                                                "endDate": "2025-02-28",
                                                                "label": "01-02-2025 - 28-02-2025"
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
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2025-02-01")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2025-02-28")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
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
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy)

            **Yêu cầu:** Cần có subscription với quyền `VIEW_STATISTICS`

            Nhóm nhảy xem phân tích chi tiết về feedback và đánh giá từ khách hàng trong khoảng thời gian được chọn.

            **Query Parameters:**
            - `startDate`: Ngày bắt đầu (yyyy-MM-dd, optional)
            - `endDate`: Ngày kết thúc (yyyy-MM-dd, optional)

            **Response bao gồm:**
            - **ratingCount:** Số lượng feedback theo từng mức rating (1, 2, 3, 4, 5 sao)
            - **summary:**
              - totalFeedbacks: Tổng số feedback
              - averageRating: Điểm đánh giá trung bình
              - highestRating: Rating cao nhất
              - lowestRating: Rating thấp nhất
            - **percentages:** Phần trăm feedback theo từng mức rating
            - **formattedAverageRating:** Điểm trung bình đã format (ví dụ: "4.25 ⭐")
            - **ratingDistribution:** Chuỗi mô tả phân bố rating (ví dụ: "5⭐: 56.82%, 4⭐: 22.73%...")
            - **trend:** So sánh với kỳ trước
              - previousPeriod: averageRating, totalFeedbacks
              - change: ratingChange, feedbackChange, trend (up/down)

            **Mục đích:**
            - Phân tích chất lượng dịch vụ dựa trên feedback
            - Xem phân bố rating để hiểu mức độ hài lòng của khách hàng
            - Theo dõi xu hướng cải thiện rating theo thời gian
            - Xác định các điểm cần cải thiện

            **Lưu ý:** Chỉ tính các feedback đã được approve và hiển thị công khai.
            """)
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
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2025-02-01")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2025-02-28")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate endDate) {
        userSubscriptionService.requirePermission(VIEW_STATISTICS);
        return ResponseEntity.ok(dashboardService.feedbackByRatingDancer(startDate, endDate));
    }

    @GetMapping("/dancer/revenue-chart")
    @Operation(
            summary = "Lấy biểu đồ doanh thu theo thời gian cho nhóm nhảy",
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy)

            **Yêu cầu:** Cần có subscription với quyền `VIEW_STATISTICS`

            Nhóm nhảy xem biểu đồ doanh thu theo thời gian để phân tích xu hướng và theo dõi tăng trưởng.

            **Query Parameters:**
            - `startDate`: Ngày bắt đầu (yyyy-MM-dd, optional)
            - `endDate`: Ngày kết thúc (yyyy-MM-dd, optional)
            - `type`: Loại biểu đồ (optional)
              - `day`: Theo ngày (mặc định) - Trả về doanh thu từng ngày
              - `month`: Theo tháng - Trả về doanh thu từng tháng

            **Response:**
            Trả về danh sách `ChartResponse` với mỗi item chứa:
            - `date`: Ngày/tháng (yyyy-MM-dd hoặc yyyy-MM)
            - `value`: Giá trị doanh thu (VND)
            - `dateLabel`: Label đã format để hiển thị (ví dụ: "01-02-2025")
            - `formattedValue`: Giá trị đã format ngắn gọn (ví dụ: "1.5M", "2M")
            - `valueLabel`: Giá trị đầy đủ đã format (ví dụ: "1,500,000 VND")
            - `dayOfWeek`: Thứ trong tuần (nếu type=day)
            - `weekOfYear`: Tuần trong năm (nếu type=day)
            - `month`: Tháng (1-12)
            - `year`: Năm

            **Mục đích:**
            - Vẽ biểu đồ line chart doanh thu theo thời gian
            - Phân tích xu hướng tăng/giảm doanh thu
            - Xác định các ngày/tháng có doanh thu cao/thấp
            - So sánh doanh thu giữa các khoảng thời gian

            **Ví dụ sử dụng:**
            - GET /dashboard/dancer/revenue-chart?startDate=2025-02-01&endDate=2025-02-28&type=day
            - GET /dashboard/dancer/revenue-chart?startDate=2025-01-01&endDate=2025-12-31&type=month
            """)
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
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2025-02-01")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2025-02-28")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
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
            description =
                    """
            **Roles:** DANCER (Nhóm nhảy)

            **Yêu cầu:** Cần có subscription với quyền `VIEW_STATISTICS`

            Nhóm nhảy xem biểu đồ số lượng booking theo thời gian để phân tích xu hướng nhận booking.

            **Query Parameters:**
            - `startDate`: Ngày bắt đầu (yyyy-MM-dd, optional)
            - `endDate`: Ngày kết thúc (yyyy-MM-dd, optional)
            - `type`: Loại biểu đồ (optional)
              - `day`: Theo ngày (mặc định) - Trả về số booking từng ngày
              - `month`: Theo tháng - Trả về số booking từng tháng

            **Response:**
            Trả về danh sách `ChartResponse` với mỗi item chứa:
            - `date`: Ngày/tháng
            - `value`: Số lượng booking
            - `dateLabel`: Label đã format
            - `formattedValue`: Số lượng đã format (ví dụ: "5", "8")
            - `valueLabel`: Label đầy đủ (ví dụ: "5 bookings")
            - Các field metadata khác (dayOfWeek, weekOfYear, month, year)

            **Mục đích:**
            - Vẽ biểu đồ bar/line chart số lượng booking theo thời gian
            - Phân tích xu hướng nhận booking (tăng/giảm)
            - Xác định các ngày/tháng có nhiều/ít booking
            - So sánh số lượng booking giữa các khoảng thời gian

            **Lưu ý:** Chỉ tính các booking đã được accept (không tính rejected/cancelled).
            """)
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
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2025-02-01")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2025-02-28")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate endDate,
            @Parameter(description = "Loại biểu đồ: 'day' (theo ngày) hoặc 'month' (theo tháng)", example = "day")
                    @RequestParam(required = false)
                    String type) {
        userSubscriptionService.requirePermission(VIEW_STATISTICS);
        return ResponseEntity.ok(dashboardService.bookingsChartDancer(startDate, endDate, type));
    }

    @GetMapping("/choreographer/feedback/count")
    @Operation(
            summary = "Lấy thống kê feedback theo rating cho biên đạo viên",
            description =
                    """
            **Roles:** CHOREOGRAPHER (Biên đạo viên)

            **Yêu cầu:** Cần có subscription với quyền `VIEW_STATISTICS`

            Biên đạo viên xem phân tích chi tiết về feedback và đánh giá từ học viên trong khoảng thời gian được chọn.

            **Query Parameters:**
            - `startDate`: Ngày bắt đầu (yyyy-MM-dd, optional)
            - `endDate`: Ngày kết thúc (yyyy-MM-dd, optional)

            **Response:** Tương tự như `/dancer/feedback/count` nhưng cho biên đạo viên.

            **Mục đích:**
            - Phân tích chất lượng giảng dạy dựa trên feedback
            - Xem phân bố rating để hiểu mức độ hài lòng của học viên
            - Theo dõi xu hướng cải thiện rating theo thời gian
            """)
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
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2025-02-01")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2025-02-28")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate endDate) {
        userSubscriptionService.requirePermission(VIEW_STATISTICS);
        return ResponseEntity.ok(dashboardService.feedbackByRating(startDate, endDate));
    }

    @GetMapping("/choreographer/revenue-chart")
    @Operation(
            summary = "Lấy biểu đồ doanh thu theo thời gian cho biên đạo viên",
            description =
                    """
            **Roles:** CHOREOGRAPHER (Biên đạo viên)

            **Yêu cầu:** Cần có subscription với quyền `VIEW_STATISTICS`

            Biên đạo viên xem biểu đồ doanh thu theo thời gian để phân tích xu hướng và theo dõi tăng trưởng.

            **Query Parameters:**
            - `startDate`: Ngày bắt đầu (yyyy-MM-dd, optional)
            - `endDate`: Ngày kết thúc (yyyy-MM-dd, optional)
            - `type`: Loại biểu đồ (optional) - `day` hoặc `month`

            **Response:** Tương tự như `/dancer/revenue-chart` nhưng cho biên đạo viên.

            **Mục đích:**
            - Vẽ biểu đồ line chart doanh thu theo thời gian
            - Phân tích xu hướng tăng/giảm doanh thu từ giảng dạy
            """)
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
                                                                "date": "2025-02-01",
                                                                "value": 1500000,
                                                                "dateLabel": "01-02-2025",
                                                                "formattedValue": "1.5M",
                                                                "valueLabel": "1,500,000 VND",
                                                                "dayOfWeek": "SATURDAY",
                                                                "weekOfYear": 5,
                                                                "month": 2,
                                                                "year": 2025
                                                              },
                                                              {
                                                                "date": "2025-02-02",
                                                                "value": 2000000,
                                                                "dateLabel": "02-02-2025",
                                                                "formattedValue": "2M",
                                                                "valueLabel": "2,000,000 VND",
                                                                "dayOfWeek": "SUNDAY",
                                                                "weekOfYear": 5,
                                                                "month": 2,
                                                                "year": 2025
                                                              }
                                                            ]
                                                            """)))
            })
    public ResponseEntity<List<ChartResponse>> revenueChart(
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2025-02-01")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2025-02-28")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate endDate,
            @Parameter(description = "Loại biểu đồ: 'day' (theo ngày) hoặc 'month' (theo tháng)", example = "day")
                    @RequestParam(required = false)
                    String type) {
        userSubscriptionService.requirePermission(VIEW_STATISTICS);
        return ResponseEntity.ok(dashboardService.revenueChart(startDate, endDate, type));
    }

    @GetMapping("/choreographer/booking-chart")
    @Operation(
            summary = "Lấy biểu đồ số lượng booking theo thời gian cho biên đạo viên",
            description =
                    """
            **Roles:** CHOREOGRAPHER (Biên đạo viên)

            **Yêu cầu:** Cần có subscription với quyền `VIEW_STATISTICS`

            Biên đạo viên xem biểu đồ số lượng booking theo thời gian để phân tích xu hướng nhận booking.

            **Query Parameters:**
            - `startDate`: Ngày bắt đầu (yyyy-MM-dd, optional)
            - `endDate`: Ngày kết thúc (yyyy-MM-dd, optional)
            - `type`: Loại biểu đồ (optional) - `day` hoặc `month`

            **Response:** Tương tự như `/dancer/booking-chart` nhưng cho biên đạo viên.

            **Mục đích:**
            - Vẽ biểu đồ bar/line chart số lượng booking theo thời gian
            - Phân tích xu hướng nhận booking giảng dạy
            """)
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
                                                                "date": "2025-02-01",
                                                                "value": 5,
                                                                "dateLabel": "01-02-2025",
                                                                "formattedValue": "5",
                                                                "valueLabel": "5 bookings",
                                                                "dayOfWeek": "SATURDAY",
                                                                "weekOfYear": 5,
                                                                "month": 2,
                                                                "year": 2025
                                                              },
                                                              {
                                                                "date": "2025-02-02",
                                                                "value": 8,
                                                                "dateLabel": "02-02-2025",
                                                                "formattedValue": "8",
                                                                "valueLabel": "8 bookings",
                                                                "dayOfWeek": "SUNDAY",
                                                                "weekOfYear": 5,
                                                                "month": 2,
                                                                "year": 2025
                                                              }
                                                            ]
                                                            """)))
            })
    public ResponseEntity<List<ChartResponse>> bookingChart(
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2025-02-01")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2025-02-28")
                    @RequestParam(required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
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
            description =
                    """
            **Roles:** ADMIN hoặc STAFF

            Admin/Staff xem thống kê tổng quan của toàn hệ thống để theo dõi và quản lý.

            **Response bao gồm:**
            - **Tổng quan người dùng:** totalUsers, totalDancers, totalChoreographers, activeUsers, inactiveUsers
            - **Người dùng hoạt động trong kỳ:** activeUsersInPeriod (distinct user có booking/giao dịch trong khoảng)
            - **Tổng quan booking:** totalBookings, activeBookings, bookingsThisMonth
            - **Doanh thu:** totalRevenue, averageRevenuePerBooking, formattedTotalRevenue, formattedAverageRevenue
            - **Tăng trưởng:** userGrowthPercent, bookingGrowthPercent, revenueGrowthPercent
            - **Tăng trưởng active:** activeUsersGrowthPercent (so sánh với kỳ trước)
            - **Tỷ lệ:** bookingCompletionRate
            - **Breakdown trạng thái:** bookingStatusBreakdown (pending, active, completed, cancelled)
            - **Thống kê tháng:** newUsersThisMonth, bookingsThisMonth

            **Mục đích:**
            - Xem tổng quan tình trạng hệ thống
            - Theo dõi tăng trưởng người dùng và booking
            - Phân tích doanh thu tổng thể
            - Đánh giá hiệu suất hệ thống

            **Lưu ý:**
            - Tất cả metrics được tính từ đầu hệ thống đến hiện tại
            - Growth rates được so sánh với tháng trước
            """)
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
            summary = "Lấy thống kê doanh thu chi tiết cho Admin",
            description =
                    """
            **Roles:** ADMIN hoặc STAFF

            Admin/Staff xem thống kê doanh thu chi tiết theo từng ngày trong khoảng thời gian được chọn.

            **Query Parameters:**
            - `startDate`: Ngày bắt đầu (yyyy-MM-dd, **bắt buộc**)
            - `endDate`: Ngày kết thúc (yyyy-MM-dd, **bắt buộc**)
            - `offset`: Số ngày bỏ qua từ đầu (optional, default: 0)

            **Response bao gồm:**
            - **dailyRevenue:** Map doanh thu theo từng ngày (key: "yyyy-MM-dd", value: VND)
            - **Tổng hợp:** totalRevenue, averageDailyRevenue, minDailyRevenue, maxDailyRevenue
            - **Ngày đặc biệt:** bestRevenueDate, worstRevenueDate
            - **Xu hướng:** revenueTrend (chênh lệch), trendDirection ("up"/"down")
            - **Formatted:** Các giá trị đã format (VND)
            - **Metadata:** startDate, endDate, totalDays

            **Mục đích:**
            - Phân tích doanh thu theo từng ngày
            - Xác định ngày có doanh thu cao/thấp nhất
            - Theo dõi xu hướng doanh thu
            - Tính toán các chỉ số trung bình

            **Ví dụ:** GET /dashboard/statistics/revenue?startDate=2025-02-01&endDate=2025-02-28&offset=5
            """)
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
                                                                "2025-02-01": 5000000.0,
                                                                "2025-02-02": 6000000.0,
                                                                "2025-02-03": 4500000.0
                                                              },
                                                              "totalRevenue": 15500000.0,
                                                              "averageDailyRevenue": 5166666.67,
                                                              "minDailyRevenue": 4500000.0,
                                                              "maxDailyRevenue": 6000000.0,
                                                              "bestRevenueDate": "2025-02-02",
                                                              "worstRevenueDate": "2025-02-03",
                                                              "revenueTrend": 500000.0,
                                                              "trendDirection": "up",
                                                              "formattedTotalRevenue": "15,500,000 VND",
                                                              "formattedAverageRevenue": "5,166,667 VND",
                                                              "formattedMinRevenue": "4,500,000 VND",
                                                              "formattedMaxRevenue": "6,000,000 VND",
                                                              "startDate": "2025-02-01",
                                                              "endDate": "2025-02-03",
                                                              "totalDays": 3
                                                            }
                                                            """)))
            })
    public ResponseEntity<RevenueStatisticsDTO> getRevenueStatistics(
            @Parameter(description = "Ngày bắt đầu (yyyy-MM-dd)", example = "2025-02-01", required = true)
                    @RequestParam
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (yyyy-MM-dd)", example = "2025-02-28", required = true)
                    @RequestParam
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate endDate,
            @Parameter(description = "Số ngày bỏ qua từ đầu (optional, default: 0)", example = "0")
                    @RequestParam(required = false, defaultValue = "0")
                    Integer offset) {
        return ResponseEntity.ok(dashboardService.getRevenueStatistics(startDate, endDate, offset));
    }

    @GetMapping("/statistic/user-growth")
    @Operation(
            summary = "Lấy thống kê tăng trưởng người dùng cho Admin",
            description =
                    """
            **Roles:** ADMIN hoặc STAFF

            Admin/Staff xem thống kê tăng trưởng số lượng người dùng mới trong N ngày gần nhất.

            **Query Parameters:**
            - `days`: Số ngày cần thống kê (mặc định: 30) - Tính từ hôm nay ngược lại

            **Response bao gồm:**
            - **dailyGrowth:** Map số user mới theo từng ngày (key: "yyyy-MM-dd", value: số lượng)
            - **Tổng hợp:** totalNewUsers, averageDailyGrowth, maxDailyGrowth, minDailyGrowth
            - **Ngày đặc biệt:** peakGrowthDate, lowestGrowthDate
            - **Xu hướng:** growthRate (%), growthTrend ("up"/"down")
            - **Formatted:** formattedAverageGrowth (ví dụ: "5.33 users/day")
            - **Metadata:** days, startDate, endDate

            **Mục đích:**
            - Theo dõi tăng trưởng số lượng người dùng mới
            - Phân tích xu hướng đăng ký
            - Xác định ngày có nhiều/ít user đăng ký nhất
            - Đánh giá hiệu quả marketing/chiến dịch

            **Ví dụ:** GET /dashboard/statistic/user-growth?days=30
            """)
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
                                                                "2025-02-01": 5,
                                                                "2025-02-02": 8,
                                                                "2025-02-03": 3
                                                              },
                                                              "totalNewUsers": 16,
                                                              "averageDailyGrowth": 5.33,
                                                              "maxDailyGrowth": 8,
                                                              "minDailyGrowth": 3,
                                                              "peakGrowthDate": "2025-02-02",
                                                              "lowestGrowthDate": "2025-02-03",
                                                              "growthRate": 15.5,
                                                              "growthTrend": "up",
                                                              "formattedAverageGrowth": "5.33 users/day",
                                                              "days": 30,
                                                              "startDate": "2025-01-02",
                                                              "endDate": "2025-02-01"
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
            summary = "Lấy thống kê tổng quan theo tuần cho Admin",
            description =
                    """
            **Roles:** ADMIN hoặc STAFF

            Admin/Staff xem thống kê tổng quan của hệ thống theo tuần.

            **Query Parameters:**
            - `weekOffset`: Offset tuần (mặc định: 0)
              - `0`: Tuần này (từ thứ 2 đến chủ nhật của tuần hiện tại)
              - `-1`: Tuần trước
              - `1`: Tuần sau
              - `-2`: 2 tuần trước, etc.

            **Response:** Tương tự như `/statistics/overview` nhưng chỉ tính trong phạm vi tuần được chọn.

            **Mục đích:**
            - Xem thống kê theo từng tuần để so sánh
            - Phân tích xu hướng theo tuần
            - Báo cáo tuần cho management

            **Ví dụ:** GET /dashboard/statistics/by-week?weekOffset=-1 (xem tuần trước)
            """)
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
            summary = "Lấy thống kê tổng quan theo tháng cho Admin",
            description =
                    """
            **Roles:** ADMIN hoặc STAFF

            Admin/Staff xem thống kê tổng quan của hệ thống theo tháng.

            **Query Parameters:**
            - `monthOffset`: Offset tháng (mặc định: 0)
              - `0`: Tháng này
              - `-1`: Tháng trước
              - `1`: Tháng sau
              - `-2`: 2 tháng trước, etc.

            **Response:** Tương tự như `/statistics/overview` nhưng chỉ tính trong phạm vi tháng được chọn.

            **Mục đích:**
            - Xem thống kê theo từng tháng để so sánh
            - Phân tích xu hướng theo tháng
            - Báo cáo tháng cho management

            **Ví dụ:** GET /dashboard/statistics/by-month?monthOffset=-1 (xem tháng trước)
            """)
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
            summary = "Lấy thống kê tổng quan theo năm cho Admin",
            description =
                    """
            **Roles:** ADMIN hoặc STAFF

            Admin/Staff xem thống kê tổng quan của hệ thống theo năm.

            **Query Parameters:**
            - `yearOffset`: Offset năm (mặc định: 0)
              - `0`: Năm nay
              - `-1`: Năm trước
              - `1`: Năm sau

            **Response:** Tương tự như `/statistics/overview` nhưng chỉ tính trong phạm vi năm được chọn.

            **Mục đích:**
            - Xem thống kê theo từng năm để so sánh
            - Phân tích xu hướng theo năm
            - Báo cáo năm cho management

            **Ví dụ:** GET /dashboard/statistics/by-year?yearOffset=-1 (xem năm trước)
            """)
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
