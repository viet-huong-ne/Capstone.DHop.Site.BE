package capstone.dhop.site.dto.response.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response cho Job Post CHOREOGRAPHER mà biên đạo đã apply")
public class ChoreographerAppliedJobPostResponse {

    // ===== APPLICATION INFO =====
    @Schema(description = "ID của application", example = "1")
    private Long applicationId;

    @Schema(description = "Ghi chú của ứng viên khi apply", example = "Tôi có 5 năm kinh nghiệm dạy K-pop...")
    private String coverNote;

    @Schema(description = "Giá đề xuất của ứng viên (nếu có)", example = "6000000")
    private BigDecimal proposedPrice;

    @Schema(
            description = "Trạng thái application",
            example = "APPLIED",
            allowableValues = {"APPLIED", "ACCEPTED", "REJECTED", "WITHDRAWN"})
    private String applicationStatus;

    @Schema(
            description = "Thời gian apply (format: dd-MM-yyyy HH:mm, timezone: Asia/Ho_Chi_Minh)",
            example = "02-01-2025 15:00")
    private String appliedAt;

    @Schema(
            description = "Thời gian cập nhật application (format: dd-MM-yyyy HH:mm, timezone: Asia/Ho_Chi_Minh)",
            example = "02-01-2025 16:00")
    private String applicationUpdatedAt;

    // ===== JOB POST INFO =====
    @Schema(description = "Thông tin đầy đủ của job post")
    private ChoreographerJobPostResponse jobPost;
}
