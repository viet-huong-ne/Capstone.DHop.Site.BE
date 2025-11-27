package capstone.dhop.site.dto.response.complain;

import capstone.dhop.site.model.enums.ComplainType;
import java.time.Instant;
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
    private Long bookingId;
    private String content; // Lý do khiếu nại từ người dùng
    private String statusCode; // Mã trạng thái kỹ thuật
    private ComplainType complainType;
    private String statusName; // Tên hiển thị thân thiện
    private String fromUserName; // Tên người tạo khiếu nại
    private String processByUserName; // Tên staff xử lý (nếu có)
    private Instant createdAt;
    private Instant updatedAt;
}

