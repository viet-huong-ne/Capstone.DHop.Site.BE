package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingConfirmCompletionRequest {
    @NotNull(message = "Booking ID không được để trống")
    @Schema(example = "1", description = "ID của booking cần xác nhận")
    private Long bookingId;

    @NotNull(message = "Rating không được để trống")
    @Min(value = 1, message = "Rating phải từ 1 đến 5")
    @Max(value = 5, message = "Rating phải từ 1 đến 5")
    @Schema(example = "5", description = "Đánh giá từ 1 đến 5 (BẮT BUỘC)")
    private Integer rating;

    @Schema(example = "Dịch vụ rất tốt, cảm ơn!", description = "Bình luận (tùy chọn)")
    private String comment;
}

