package capstone.dhop.site.dto.request.booking;

import static capstone.dhop.site.exception.ErrorConstant.*;

import capstone.dhop.site.exception.ErrorKey;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(
        description =
                """
                Request body để tạo đánh giá (feedback) cho booking.

                **Dành cho:** USER (Customer - Owner của booking)

                **Mục đích:** Customer đánh giá provider (nhóm nhảy hoặc biên đạo viên) sau khi booking hoàn thành.

                **Lưu ý:**
                - Chỉ customer của booking mới được tạo feedback
                - Booking phải ở trạng thái BOOKING_COMPLETE
                - Comment sẽ được kiểm tra bằng AI để phát hiện nội dung không phù hợp
                - toUser sẽ được xác định tự động dựa trên booking (dancer hoặc choreographer)
                """)
public class BookingFeedbackRequest {

    @NotBlank(message = "Comment không được để trống")
    @Size(max = 2000, message = "Comment không được vượt quá 2000 ký tự")
    @ErrorKey(@ErrorKey.Mapping(constraint = NotBlank.class, error = COMMENT_NOT_BLANK))
    @Schema(
            description =
                    """
                    Nhận xét/đánh giá về provider (bắt buộc).

                    **Lưu ý:**
                    - Tối đa 2000 ký tự
                    - Sẽ được kiểm tra bằng AI để phát hiện nội dung không phù hợp
                    - Nếu chứa nội dung không phù hợp sẽ báo lỗi INAPPROPRIATE_CONTENT
                    """,
            example = "Nhóm nhảy rất chuyên nghiệp, biểu diễn xuất sắc và đúng giờ. Rất hài lòng với dịch vụ!",
            maxLength = 2000)
    private String comment;

    @NotNull(message = "Rating không được để trống")
    @Min(value = 1, message = "Rating phải từ 1 đến 5")
    @Max(value = 5, message = "Rating phải từ 1 đến 5")
    @ErrorKey(@ErrorKey.Mapping(constraint = NotNull.class, error = RATING_VALUE))
    @Schema(
            description =
                    """
                    Điểm đánh giá (bắt buộc).

                    **Giá trị:**
                    - 1: Rất không hài lòng
                    - 2: Không hài lòng
                    - 3: Bình thường
                    - 4: Hài lòng
                    - 5: Rất hài lòng
                    """,
            example = "5",
            minimum = "1",
            maximum = "5")
    private Integer rating;

    @NotNull(message = "Booking ID không được để trống")
    @ErrorKey(@ErrorKey.Mapping(constraint = NotNull.class, error = BOOKING_FEEDBACK))
    @Schema(
            description =
                    """
                    ID của booking cần đánh giá (bắt buộc).

                    **Lưu ý:**
                    - Booking phải tồn tại
                    - Booking phải ở trạng thái BOOKING_COMPLETE
                    - Chỉ customer của booking mới được tạo feedback
                    - toUser (provider) sẽ được xác định tự động từ booking
                    """,
            example = "123")
    private Long bookingId;
}
