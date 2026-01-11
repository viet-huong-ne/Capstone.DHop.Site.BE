package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request body để tạo Job Post mới")
public class JobPostCreateRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự")
    @Schema(description = "Tiêu đề công việc", example = "Cần thuê nhóm nhảy cho đám cưới")
    private String title;

    @Size(max = 5000, message = "Mô tả không được vượt quá 5000 ký tự")
    @Schema(description = "Mô tả chi tiết công việc", example = "Cần nhóm nhảy 5 người, biểu diễn 3 bài...")
    private String description;

    @NotNull(message = "Loại provider không được để trống")
    @Schema(
            description = "Loại provider cần tuyển",
            example = "DANCER",
            allowableValues = {"DANCER", "CHOREOGRAPHER"})
    private String providerType;

    @NotNull(message = "Giá đề xuất không được để trống")
    @DecimalMin(value = "0", message = "Giá đề xuất phải lớn hơn hoặc bằng 0")
    @Schema(description = "Giá đề xuất của khách hàng (VND)", example = "5000000")
    private BigDecimal expectedPrice;

    // ===== Schedule fields =====

    @Schema(description = "Ngày diễn ra sự kiện (cho DANCER booking)", example = "2025-01-15")
    private LocalDate eventDate;

    @Schema(description = "Giờ bắt đầu (cho DANCER booking)", example = "18:00:00")
    private LocalTime startTime;

    @Schema(description = "Giờ kết thúc (cho DANCER booking)", example = "20:00:00")
    private LocalTime endTime;

    @Schema(description = "Số buổi tập (cho CHOREOGRAPHER booking)", example = "10")
    private Integer numberOfSessions;

    // ===== Location =====

    @Schema(description = "ID khu vực", example = "1")
    private Long areaId;

    @Schema(description = "Địa chỉ chi tiết", example = "123 Đường ABC, Quận 1, TP.HCM")
    private String locationText;

    // ===== Expiration =====

    @Schema(
            description = "Thời gian hết hạn (ISO-8601). Nếu không set, mặc định 7 ngày",
            example = "2025-01-10T00:00:00Z")
    private Instant expiresAt;

    // ===== DANCER-specific fields =====
    // goalId đã được khai báo ở dưới (dùng chung cho cả DANCER và CHOREOGRAPHER)

    @Schema(
            description = "Link tham khảo cho phong cách nhảy (cho DANCER)",
            example = "https://youtube.com/watch?v=example")
    private String referenceLink;

    @Schema(
            description =
                    "Danh sách ID thể loại nhảy (lookup platform-managed). Lấy từ GET /dance-types. Dùng cho cả DANCER và CHOREOGRAPHER",
            example = "[1, 2, 3]")
    private List<Long> danceTypeIds;

    @Schema(description = "Bài hát cụ thể (cho DANCER)", example = "Shape of You - Ed Sheeran")
    private String specificSong;

    @Schema(description = "Thời lượng biểu diễn (phút, cho DANCER)", example = "30")
    private Integer performanceDurationMinutes;

    @Schema(
            description = "Loại booking (cho DANCER)",
            example = "STANDARD_BOOKING",
            allowableValues = {"STANDARD_BOOKING", "URGENT_BOOKING"})
    private String bookingType;

    @Schema(description = "Số lượng thành viên nhóm cần thuê (cho DANCER)", example = "5")
    private Integer numberOfPeople;

    @Schema(
            description = "Danh sách link bài hát mong muốn (cho DANCER)",
            example = "[\"https://youtube.com/watch?v=song1\", \"https://youtube.com/watch?v=song2\"]")
    private List<String> desiredSongLinks;

    // ===== Goal (dùng chung cho cả DANCER và CHOREOGRAPHER) =====

    @Schema(
            description =
                    """
            ID mục tiêu booking (bắt buộc).

            - Cho DANCER: Lấy từ GET /booking-goals/active?providerType=DANCER
            - Cho CHOREOGRAPHER: Lấy từ GET /booking-goals/active?providerType=CHOREOGRAPHER

            **Lưu ý:** Chỉ cần truyền ID, không cần truyền toàn bộ nội dung của goal.
            """,
            example = "1")
    private Long goalId;

    // ===== CHOREOGRAPHER-specific fields =====
    // danceTypeIds và goalId đã được khai báo ở trên (dùng chung cho cả DANCER và CHOREOGRAPHER)

    @Schema(description = "Số lượng học viên tổng (cho CHOREOGRAPHER)", example = "15")
    private Integer numberOfStudents;

    @Schema(
            description =
                    """
            Số lượng học viên nam (cho CHOREOGRAPHER, optional).

            **Validation:** Nếu nhập cả male và female → numberOfStudents = male + female
            """,
            example = "8")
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
}
