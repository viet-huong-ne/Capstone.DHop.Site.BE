package capstone.dhop.site.dto.response.complain;

import capstone.dhop.site.model.enums.ComplainType;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

/**
 * Response khi tạo complain thành công
 * content: Lý do khiếu nại từ người dùng
 */
@Getter
@Builder
public class CreateComplainResponse {

    private Long id;
    private Long bookingId; // Nullable - only for booking complains
    private Long userSubscriptionId; // Nullable - only for subscription complains
    private String content; // Lý do khiếu nại từ người dùng
    private String statusCode; // Mã trạng thái kỹ thuật
    private ComplainType complainType;
    private String statusName; // Tên hiển thị thân thiện
    private String fromUserName; // Tên người tạo khiếu nại
    private Instant createdAt;
    private String message;
}
