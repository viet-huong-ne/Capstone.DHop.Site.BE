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
    private Integer refundPercentage; // Phần trăm hoàn tiền
    private BigDecimal refundAmount; // Số tiền hoàn lại
    private Long walletTransactionId; // ID giao dịch hoàn tiền
    private String fromUserName; // Tên người tạo khiếu nại
    private String processByUserName; // Tên staff xử lý
    private Instant createdAt;
    private Instant updatedAt;
    private String message;
}

