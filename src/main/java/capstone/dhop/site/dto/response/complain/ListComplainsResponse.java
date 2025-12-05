package capstone.dhop.site.dto.response.complain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

/**
 * Response danh sách complain
 * content: Lý do khiếu nại từ người dùng
 */
@Getter
@Builder
public class ListComplainsResponse {

    private Long id;
    private Long bookingId; // Nullable - only for booking complains
    private Long userSubscriptionId; // Nullable - only for subscription complains
    private String content; // Lý do khiếu nại từ người dùng
    private String statusCode; // Mã trạng thái kỹ thuật
    private String statusName; // Tên hiển thị thân thiện
    private String complainTypeCode; // Mã complain type
    private String complainTypeName; // Tên complain type thân thiện
    private String complainTypeDescription; // Mô tả complain type
    private List<String> evidenceUrls; // Danh sách URL bằng chứng
    private BigDecimal refundAmount; // Tổng số tiền hoàn (nếu có)
    private Integer refundPercentage; // Tổng phần trăm hoàn (nếu có)

    // Chi tiết phân bổ refund
    private Integer platformRefundPercentage;
    private BigDecimal platformRefundAmount;
    private Integer providerRefundPercentage;
    private BigDecimal providerRefundAmount;
    private Integer customerRefundPercentage;
    private BigDecimal customerRefundAmount;
    private String fromUserName; // Tên người tạo khiếu nại
    private String processByUserName; // Tên staff xử lý (nếu có)
    private Boolean isComplainCancel; // true nếu người dùng hiện tại có thể hủy complain này
    private Instant createdAt;
    private Instant updatedAt;
}
