package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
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
@Schema(description = "Request body để cập nhật Job Post (DANCER)")
public class DancerJobPostUpdateRequest {

    @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự")
    @Schema(
            description = "Tiêu đề công việc (optional - chỉ gửi nếu muốn cập nhật)",
            example = "Cần thuê nhóm nhảy K-pop cho đám cưới (đã cập nhật)")
    private String title;

    @Size(max = 5000, message = "Mô tả không được vượt quá 5000 ký tự")
    @Schema(
            description = "Mô tả chi tiết công việc (optional - chỉ gửi nếu muốn cập nhật)",
            example = "Cần nhóm nhảy 5-6 người, biểu diễn 3 bài K-pop tại tiệc cưới. Đã cập nhật thời gian.")
    private String description;

    @DecimalMin(value = "0", message = "Giá đề xuất phải lớn hơn hoặc bằng 0")
    @Schema(
            description = "Giá đề xuất của khách hàng (VND, optional - chỉ gửi nếu muốn cập nhật)",
            example = "5500000")
    private BigDecimal expectedPrice;

    // ===== Schedule fields =====

    @Schema(description = "Ngày diễn ra sự kiện", example = "2025-01-20")
    private LocalDate eventDate;

    @Schema(description = "Giờ bắt đầu", example = "19:00:00")
    private LocalTime startTime;

    @Schema(description = "Giờ kết thúc", example = "21:00:00")
    private LocalTime endTime;

    // ===== Location =====

    @Schema(description = "ID khu vực", example = "2")
    private Long areaId;

    @Schema(description = "Địa chỉ chi tiết", example = "456 Đường XYZ, Quận 2, TP.HCM")
    private String locationText;

    // ===== Expiration =====

    @Schema(description = "Thời gian hết hạn mới", example = "2025-01-15T00:00:00Z")
    private Instant expiresAt;

    // ===== DANCER-specific fields =====

    @Schema(
            description = """
            ID mục tiêu booking (lấy từ GET /booking-goals/active?providerType=DANCER).
            
            **Lưu ý:** Chỉ cần truyền ID, không cần truyền toàn bộ nội dung của goal.
            """,
            example = "1")
    private Long goalId;

    @Schema(
            description = "Link tham khảo cho phong cách nhảy (cho DANCER)",
            example = "https://youtube.com/watch?v=example")
    private String referenceLink;

    @Schema(
            description = "Danh sách ID thể loại nhảy (lookup platform-managed). Lấy từ GET /dance-types",
            example = "[1, 2, 3]")
    private List<Long> danceTypeIds;

    @Schema(description = "Bài hát cụ thể (cho DANCER)", example = "Shape of You - Ed Sheeran")
    private String specificSong;

    @Schema(description = "Thời lượng biểu diễn (phút, cho DANCER)", example = "30")
    private Integer performanceDurationMinutes;

    @Schema(description = "Số lượng thành viên nhóm cần thuê (cho DANCER)", example = "5")
    private Integer numberOfPeople;

    @Schema(
            description = "Danh sách link bài hát mong muốn (cho DANCER)",
            example = "[\"https://youtube.com/watch?v=song1\", \"https://youtube.com/watch?v=song2\"]")
    private List<String> desiredSongLinks;
}
