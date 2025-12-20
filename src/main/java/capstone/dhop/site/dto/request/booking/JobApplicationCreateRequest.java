package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request body để ứng tuyển vào Job Post")
public class JobApplicationCreateRequest {

    @Size(max = 2000, message = "Ghi chú không được vượt quá 2000 ký tự")
    @Schema(
            description = "Ghi chú/lời nhắn khi ứng tuyển",
            example = "Tôi có 5 năm kinh nghiệm biểu diễn tại các sự kiện lớn...")
    private String coverNote;

    @DecimalMin(value = "0", message = "Giá đề xuất phải lớn hơn hoặc bằng 0")
    @Schema(
            description = "Giá đề xuất của ứng viên. Nếu không điền, sẽ sử dụng giá expectedPrice của Job Post",
            example = "6000000")
    private BigDecimal proposedPrice;
}
