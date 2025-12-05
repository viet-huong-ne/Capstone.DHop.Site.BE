package capstone.dhop.site.dto.response.complain;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

/**
 * Response khi staff từ chối complain
 * resolutionNote: Lý do từ chối từ staff
 */
@Getter
@Builder
public class DenyComplainResponse {

    private Long id;
    private Long bookingId; // Nullable - only for booking complains
    private Long userSubscriptionId; // Nullable - only for subscription complains
    private String content; // Lý do khiếu nại từ người dùng
    private String statusCode; // Mã trạng thái kỹ thuật
    private String statusName; // Tên hiển thị thân thiện
    private String resolutionNote; // Lý do từ chối từ staff
    private String fromUserName; // Tên người tạo khiếu nại
    private String processByUserName; // Tên staff xử lý
    private Instant createdAt;
    private Instant updatedAt;
    private String message;
}
