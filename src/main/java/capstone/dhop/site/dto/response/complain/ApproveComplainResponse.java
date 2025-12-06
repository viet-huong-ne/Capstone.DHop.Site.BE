package capstone.dhop.site.dto.response.complain;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

/**
 * Response khi staff chấp nhận complain
 * resolutionNote: Ghi chú xử lý của staff
 */
@Getter
@Builder
public class ApproveComplainResponse {

    private Long id;
    private Long bookingId; // Nullable - only for booking complains
    private Long userSubscriptionId; // Nullable - only for subscription complains
    private String content; // Lý do khiếu nại từ người dùng
    private String statusCode; // Mã trạng thái kỹ thuật
    private String statusName; // Tên hiển thị thân thiện
    private String resolutionNote; // Ghi chú xử lý của staff
    private String fromUserName; // Tên người tạo khiếu nại
    private String processByUserName; // Tên staff xử lý
    private Instant createdAt;
    private Instant updatedAt;
    private String message;
}
