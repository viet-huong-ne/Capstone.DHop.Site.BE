package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerDetailResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response cho Job Application")
public class JobApplicationResponse {

    @Schema(description = "ID của application", example = "1")
    private Long id;

    @Schema(description = "ID của job post", example = "1")
    private Long jobPostId;

    // ===== Provider Info =====

    @Schema(description = "Thông tin user của provider")
    private UserResponse providerUser;

    @Schema(description = "Thông tin dancer profile (nếu provider là dancer)")
    private DancerDetailResponse dancerProfile;

    @Schema(description = "Thông tin choreographer profile (nếu provider là choreographer)")
    private ChoreographerResponse choreographerProfile;

    // ===== Application Content =====

    @Schema(description = "Ghi chú của ứng viên", example = "Tôi có 5 năm kinh nghiệm...")
    private String coverNote;

    @Schema(description = "Giá đề xuất của ứng viên", example = "6000000")
    private BigDecimal proposedPrice;

    @Schema(description = "Giá đề xuất có khác với expectedPrice không", example = "true")
    private Boolean priceChanged;

    // ===== Status =====

    @Schema(description = "Trạng thái application", example = "APPLIED")
    private String status;

    // ===== Timestamps =====

    @Schema(
            description = "Thời gian apply (format: dd-MM-yyyy HH:mm, timezone: Asia/Ho_Chi_Minh)",
            example = "02-01-2025 15:00")
    private String appliedAt;

    @Schema(
            description = "Thời gian cập nhật (format: dd-MM-yyyy HH:mm, timezone: Asia/Ho_Chi_Minh)",
            example = "02-01-2025 16:00")
    private String updatedAt;
}
