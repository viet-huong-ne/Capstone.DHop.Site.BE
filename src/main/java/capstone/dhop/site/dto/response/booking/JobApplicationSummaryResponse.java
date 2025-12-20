package capstone.dhop.site.dto.response.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response tóm tắt cho Job Application (cho provider xem các đơn của mình)")
public class JobApplicationSummaryResponse {

    @Schema(description = "ID của application", example = "1")
    private Long id;

    @Schema(description = "Thông tin job post đã apply")
    private JobPostResponse jobPost;

    @Schema(description = "Ghi chú của ứng viên", example = "Tôi có 5 năm kinh nghiệm...")
    private String coverNote;

    @Schema(description = "Giá đề xuất của ứng viên", example = "6000000")
    private BigDecimal proposedPrice;

    @Schema(description = "Trạng thái application", example = "APPLIED")
    private String status;

    @Schema(
            description = "Thời gian apply (format: dd-MM-yyyy HH:mm, timezone: Asia/Ho_Chi_Minh)",
            example = "02-01-2025 15:00")
    private String appliedAt;

    @Schema(
            description = "Thời gian cập nhật (format: dd-MM-yyyy HH:mm, timezone: Asia/Ho_Chi_Minh)",
            example = "02-01-2025 16:00")
    private String updatedAt;
}
