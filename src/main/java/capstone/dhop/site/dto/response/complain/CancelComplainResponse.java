package capstone.dhop.site.dto.response.complain;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

/**
 * Response khi người dùng hủy complain
 */
@Getter
@Builder
public class CancelComplainResponse {

    private Long id;
    private Long bookingId; // Nullable - only for booking complains
    private Long userSubscriptionId; // Nullable - only for subscription complains
    private String content; // Lý do khiếu nại từ người dùng
    private String statusCode; // Mã trạng thái kỹ thuật
    private String statusName; // Tên hiển thị thân thiện
    private String fromUserName; // Tên người tạo khiếu nại
    private String cancelByUserName; // Tên người hủy khiếu nại
    private Instant createdAt;
    private Instant updatedAt;
    private String message;
}
