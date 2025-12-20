package capstone.dhop.site.dto.response.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response chứa thông tin đánh giá (feedback) của booking")
public class BookingFeedbackResponse {

    @Schema(description = "ID của feedback", example = "456")
    private Long id;

    @Schema(
            description = "Nhận xét/đánh giá về provider",
            example = "Nhóm nhảy rất chuyên nghiệp, biểu diễn xuất sắc và đúng giờ. Rất hài lòng với dịch vụ!")
    private String comment;

    @Schema(
            description =
                    """
                    Điểm đánh giá (1-5 sao).

                    **Giá trị:**
                    - 1: Rất không hài lòng
                    - 2: Không hài lòng
                    - 3: Bình thường
                    - 4: Hài lòng
                    - 5: Rất hài lòng
                    """,
            example = "5")
    private Integer rating;

    @Schema(description = "Tên người đánh giá (customer - người tạo feedback)", example = "Nguyễn Văn A")
    private String fromUser;

    @Schema(
            description =
                    """
                    Trạng thái của feedback.

                    **Các giá trị:**
                    - `BOOKING_FEEDBACK_VISIBLE`: Feedback hiển thị công khai
                    - `BOOKING_FEEDBACK_HIDDEN`: Feedback bị ẩn
                    - `BOOKING_FEEDBACK_REPORTED`: Feedback bị báo cáo
                    """,
            example = "BOOKING_FEEDBACK_VISIBLE")
    private String status;

    @Schema(
            description = "Tên người được đánh giá (provider - nhóm nhảy hoặc biên đạo viên)",
            example = "Nhóm nhảy ABC")
    private String toUser;

    @Schema(description = "Thời gian tạo feedback (format: ISO-8601)", example = "2025-01-15T10:30:00Z")
    private String createdAt;
}
