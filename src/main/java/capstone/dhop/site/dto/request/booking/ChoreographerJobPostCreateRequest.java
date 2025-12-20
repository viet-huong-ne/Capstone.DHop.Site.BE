package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request body để tạo Job Post mới cho CHOREOGRAPHER")
public class ChoreographerJobPostCreateRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự")
    @Schema(description = "Tiêu đề công việc", example = "Cần biên đạo dạy nhóm nhảy cơ bản")
    private String title;

    @Size(max = 5000, message = "Mô tả không được vượt quá 5000 ký tự")
    @Schema(description = "Mô tả chi tiết công việc")
    private String description;

    @NotNull(message = "Giá đề xuất không được để trống")
    @DecimalMin(value = "0", message = "Giá đề xuất phải lớn hơn hoặc bằng 0")
    @Schema(description = "Giá đề xuất của khách hàng (VND)", example = "5000000")
    private BigDecimal expectedPrice;

    // ===== Schedule & location =====

    @Schema(description = "Số buổi tập (cho CHOREOGRAPHER)", example = "10")
    private Integer numberOfSessions;

    @Schema(description = "Thời lượng mỗi buổi tập (phút, cho CHOREOGRAPHER)", example = "90")
    private Integer sessionDurationMinutes;

    @Schema(description = "ID khu vực", example = "1")
    private Long areaId;

    @Schema(description = "Địa chỉ chi tiết", example = "123 Đường ABC, Quận 1, TP.HCM")
    private String locationText;

    // ===== Expiration =====

    @Schema(
            description = "Thời gian hết hạn (ISO-8601). Nếu không set, mặc định 7 ngày",
            example = "2025-01-10T00:00:00Z")
    private Instant expiresAt;

    // ===== CHOREOGRAPHER-specific fields =====

    @Schema(
            description = "Danh sách ID thể loại nhảy (lookup platform-managed). Lấy từ GET /dance-types",
            example = "[1, 2, 3]")
    private List<Long> danceTypeIds;

    @Schema(
            description =
                    "ID mục tiêu booking (cho CHOREOGRAPHER). Lấy từ GET /booking-goals/active?providerType=CHOREOGRAPHER",
            example = "1")
    private Long goalId;

    @Schema(description = "Số lượng học viên (cho CHOREOGRAPHER)", example = "15")
    private Integer numberOfStudents;

    @Schema(description = "Độ tuổi trung bình (cho CHOREOGRAPHER)", example = "20")
    private Integer averageAge;

    @Schema(
            description = "ID trình độ học viên (lookup platform-managed). Lấy từ GET /student-levels/active",
            example = "3")
    private Long studentLevelId;

    @Schema(description = "Trình độ hiện tại (fallback text)", example = "BEGINNER")
    private String currentLevel;

    @Schema(
            description = "Giới tính học viên (cho CHOREOGRAPHER)",
            example = "MIXED",
            allowableValues = {"MALE", "FEMALE", "MIXED"})
    private String studentGender;

    @Schema(description = "Loại địa điểm (cho CHOREOGRAPHER)", example = "STUDIO")
    private String locationType;
}
