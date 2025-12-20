package capstone.dhop.site.dto.request.booking;

import static capstone.dhop.site.exception.ErrorConstant.ID_NOT_NULL;

import capstone.dhop.site.exception.ErrorKey;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(
        description =
                """
                Request body để cập nhật đánh giá (feedback) đã tạo.

                **Dành cho:** USER (Customer - Owner của feedback)

                **Mục đích:** Customer chỉnh sửa đánh giá đã tạo trước đó.

                **Lưu ý:**
                - Chỉ owner (người tạo feedback) mới được cập nhật
                - Comment và rating đều optional (chỉ cập nhật field được gửi)
                - Comment sẽ được kiểm tra bằng AI để phát hiện nội dung không phù hợp
                """)
public class UpdateBookingFeedbackRequest {

    @NotNull(message = "Feedback ID không được để trống")
    @ErrorKey(@ErrorKey.Mapping(constraint = NotNull.class, error = ID_NOT_NULL))
    @Schema(description = "ID của feedback cần cập nhật (bắt buộc)", example = "456")
    private Long id;

    @Size(max = 2000, message = "Comment không được vượt quá 2000 ký tự")
    @Schema(
            description =
                    """
                    Nhận xét/đánh giá mới (optional).

                    **Lưu ý:**
                    - Tối đa 2000 ký tự
                    - Nếu không gửi, comment sẽ giữ nguyên giá trị cũ
                    - Sẽ được kiểm tra bằng AI để phát hiện nội dung không phù hợp
                    """,
            example = "Cập nhật: Nhóm nhảy rất chuyên nghiệp và nhiệt tình!",
            maxLength = 2000)
    private String comment;

    @Min(value = 1, message = "Rating phải từ 1 đến 5")
    @Max(value = 5, message = "Rating phải từ 1 đến 5")
    @Schema(
            description =
                    """
                    Điểm đánh giá mới (optional).

                    **Giá trị:**
                    - 1: Rất không hài lòng
                    - 2: Không hài lòng
                    - 3: Bình thường
                    - 4: Hài lòng
                    - 5: Rất hài lòng

                    **Lưu ý:** Nếu không gửi, rating sẽ giữ nguyên giá trị cũ
                    """,
            example = "5",
            minimum = "1",
            maximum = "5")
    private Integer rating;
}
