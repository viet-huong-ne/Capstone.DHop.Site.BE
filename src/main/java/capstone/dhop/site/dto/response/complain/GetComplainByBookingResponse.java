package capstone.dhop.site.dto.response.complain;

import capstone.dhop.site.model.enums.ComplainType;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

/**
 * Response chi tiết complain theo booking ID
 * content: Lý do khiếu nại từ người dùng
 * resolutionNote: Ghi chú xử lý của staff (nếu có)
 */
@Getter
@Builder
public class GetComplainByBookingResponse {

    private Long id;
    private Long bookingId;
    private String content; // Lý do khiếu nại từ người dùng
    private String statusCode; // Mã trạng thái kỹ thuật
    private ComplainType complainType;
    private String statusName; // Tên hiển thị thân thiện
    private String previousStatusCode; // Mã trạng thái trước đó
    private String previousStatusName; // Tên hiển thị thân thiện cho trạng thái trước đó
    private String fromUserName; // Tên người tạo khiếu nại
    private String cancelByUserName; // Tên người hủy khiếu nại (nếu có)
    private String processByUserName; // Tên staff xử lý (nếu có)
    private Boolean isComplainCancel; // true nếu người dùng hiện tại có thể hủy complain này
    private String resolutionNote; // Ghi chú xử lý của staff (nếu có)
    private String evidenceUrl; // Danh sách URL bằng chứng (JSON array)
    private Integer refundPercentage; // Phần trăm hoàn tiền (nếu có)
    private BigDecimal refundAmount; // Số tiền hoàn lại (nếu có)
    private Long walletTransactionId; // ID giao dịch hoàn tiền (nếu có)
    private Long paymentId; // ID payment liên quan (nếu có)
    private Instant createdAt;
    private Instant updatedAt;

    // Chi tiết phân bổ refund
    private Integer platformRefundPercentage;
    private BigDecimal platformRefundAmount;
    private Integer providerRefundPercentage;
    private BigDecimal providerRefundAmount;
    private Integer customerRefundPercentage;
    private BigDecimal customerRefundAmount;
}
