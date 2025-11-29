package capstone.dhop.site.dto.response.complain;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

/**
 * Response khi staff hoàn tất xử lý complain
 * resolutionNote: Ghi chú xử lý cuối cùng của staff
 */
@Getter
@Builder
public class CompleteComplainResponse {

    private Long id;
    private Long bookingId;
    private String content; // Lý do khiếu nại từ người dùng
    private String statusCode; // Mã trạng thái kỹ thuật
    private String statusName; // Tên hiển thị thân thiện
    private String resolutionNote; // Ghi chú xử lý cuối cùng của staff

    // Platform refund information
    private Integer platformRefundPercentage;
    private BigDecimal platformRefundAmount;
    private Long platformRefundTransactionId;

    // Provider refund information
    private Integer providerRefundPercentage;
    private BigDecimal providerRefundAmount;
    private Long providerRefundTransactionId;

    // Customer refund information
    private Integer customerRefundPercentage;
    private BigDecimal customerRefundAmount;
    private Long customerRefundTransactionId;

    // Total booking amount
    private BigDecimal totalBookingAmount;

    // Booking status information
    private String bookingStatusCode;
    private String bookingStatusName;
    private String bookingStatusDescription; // Mô tả chi tiết tình trạng

    // Complain status information
    private String complainStatusCode;
    private String complainStatusName;

    private String fromUserName; // Tên người tạo khiếu nại
    private String processByUserName; // Tên staff xử lý
    private Instant createdAt;
    private Instant updatedAt;
    private String message;
}
