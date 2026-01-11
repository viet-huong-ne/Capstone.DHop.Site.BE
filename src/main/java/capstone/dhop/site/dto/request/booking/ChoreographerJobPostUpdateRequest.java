package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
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
@Schema(description = "Request body để cập nhật Job Post (CHOREOGRAPHER)")
public class ChoreographerJobPostUpdateRequest {

    @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự")
    @Schema(
            description = "Tiêu đề công việc (optional - chỉ gửi nếu muốn cập nhật)",
            example = "Cần biên đạo dạy nhóm nhảy K-pop cơ bản (đã cập nhật)")
    private String title;

    @Size(max = 5000, message = "Mô tả không được vượt quá 5000 ký tự")
    @Schema(
            description = "Mô tả chi tiết công việc (optional - chỉ gửi nếu muốn cập nhật)",
            example =
                    "Nhóm 15 học viên, độ tuổi 18-25, muốn học K-pop dance cơ bản. Có thể sắp xếp lịch linh hoạt theo biên đạo. Đã cập nhật số buổi tập.")
    private String description;

    @DecimalMin(value = "0", message = "Giá đề xuất phải lớn hơn hoặc bằng 0")
    @Schema(description = "Giá đề xuất của khách hàng (VND, optional - chỉ gửi nếu muốn cập nhật)", example = "5500000")
    private BigDecimal expectedPrice;

    // ===== Schedule & location =====

    @Schema(description = "Số buổi tập", example = "12")
    private Integer numberOfSessions;

    // ============================================================
    // FE NOTE: sessionDurationMinutes đã được bỏ
    // ============================================================
    // Khách hàng tự quyết định thời lượng mỗi buổi tập thông qua
    // durationMinutes trong trainingSessionRequests (tối thiểu 30 phút).
    // Không còn field sessionDurationMinutes ở job post level.
    // ============================================================

    @Schema(description = "ID khu vực", example = "2")
    private Long areaId;

    @Schema(description = "Địa chỉ chi tiết", example = "456 Đường XYZ, Quận 2, TP.HCM")
    private String locationText;

    // ===== Expiration =====

    @Schema(description = "Thời gian hết hạn mới", example = "2025-01-15T00:00:00Z")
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

    @Schema(description = "Số lượng học viên tổng (cho CHOREOGRAPHER)", example = "15")
    private Integer numberOfStudents;

    @Schema(description = "Số lượng học viên nam (cho CHOREOGRAPHER, optional)", example = "8")
    private Integer numberOfMaleStudents;

    @Schema(description = "Số lượng học viên nữ (cho CHOREOGRAPHER, optional)", example = "7")
    private Integer numberOfFemaleStudents;

    @Schema(description = "Độ tuổi trung bình (cho CHOREOGRAPHER)", example = "20")
    private Integer averageAge;

    @Schema(
            description =
                    """
            ID trình độ học viên (lookup platform-managed). Lấy từ GET /student-levels/active.

            **Lưu ý:** currentLevel sẽ tự động lấy từ studentLevel.getName() khi có studentLevelId.
            FE không cần và không thể gửi currentLevel trong payload.
            """,
            example = "3")
    private Long studentLevelId;

    @Schema(
            description = "Giới tính học viên (cho CHOREOGRAPHER)",
            example = "BOTH",
            allowableValues = {"MALE", "FEMALE", "BOTH"})
    private String studentGender;

    @Schema(
            description = "Link tham khảo cho phong cách nhảy mong muốn (optional)",
            example = "https://www.youtube.com/watch?v=dQw4w9WgXcQ")
    private String referenceLink;

    @Schema(
            description = "Danh sách link bài hát/video mong muốn (optional)",
            example = "[\"https://www.youtube.com/watch?v=song1\", \"https://www.youtube.com/watch?v=song2\"]")
    private List<String> desiredSongLinks;
}
