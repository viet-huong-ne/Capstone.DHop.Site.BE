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
/**
 * Request DTO để tạo Job Post CHOREOGRAPHER.
 *
 * <p><b>Dành cho:</b> USER (Customer) - Khách hàng đăng tin tìm biên đạo viên
 *
 * <p><b>Mục đích:</b> Customer tạo job post để tìm biên đạo viên phù hợp, sau đó các biên đạo viên sẽ apply vào.
 *
 * <p><b>Luồng:</b>
 * <ol>
 *   <li>Customer tạo job post → Status = OPEN</li>
 *   <li>Các biên đạo viên xem và apply vào job</li>
 *   <li>Customer xem danh sách ứng viên</li>
 *   <li>Customer chọn một ứng viên → Tạo booking PENDING</li>
 *   <li>Customer thanh toán → Booking ACTIVATED</li>
 * </ol>
 */
@Schema(
        description =
                """
        Request body để tạo Job Post mới cho CHOREOGRAPHER.

        **Dành cho:** USER (Customer) - Khách hàng đăng tin tìm biên đạo viên

        **Mục đích:** Tạo job post để tìm biên đạo viên phù hợp, các biên đạo viên sẽ apply vào job này.
        """)
public class ChoreographerJobPostCreateRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự")
    @Schema(
            description = "Tiêu đề công việc (bắt buộc, tối đa 255 ký tự)",
            example = "Cần biên đạo dạy nhóm nhảy K-pop cơ bản")
    private String title;

    @Size(max = 5000, message = "Mô tả không được vượt quá 5000 ký tự")
    @Schema(
            description = "Mô tả chi tiết công việc (tối đa 5000 ký tự)",
            example =
                    "Nhóm 15 học viên, độ tuổi 18-25, muốn học K-pop dance cơ bản. Có thể sắp xếp lịch linh hoạt theo biên đạo.")
    private String description;

    @NotNull(message = "Giá đề xuất không được để trống")
    @DecimalMin(value = "0", message = "Giá đề xuất phải lớn hơn hoặc bằng 0")
    @Schema(
            description =
                    "Giá đề xuất của khách hàng (VND, bắt buộc). Đây là giá tham khảo, provider có thể đề xuất giá khác khi apply.",
            example = "5000000")
    private BigDecimal expectedPrice;

    // ===== Schedule & location =====

    @Schema(
            description =
                    "Số buổi tập dự kiến (ví dụ: 10 buổi, 12 buổi). Nếu có trainingSessionRequests thì sẽ tự động tính từ số lượng sessions.",
            example = "10")
    private Integer numberOfSessions;

    @Schema(
            description =
                    """
            Danh sách các buổi tập dự kiến với ngày giờ cụ thể (optional).

            **Nếu có:**
            - Sẽ tự động tính numberOfSessions từ số lượng sessions trong danh sách
            - Mỗi session cần có: durationMinutes (tối thiểu 30 phút) và scheduledTime (format: yyyy-MM-dd HH:mm:ss)
            - scheduledTime phải là thời gian trong tương lai
            - Khách hàng tự quyết định thời lượng mỗi buổi tập (tối thiểu 30 phút)

            **Nếu không có:**
            - Biên đạo sẽ đề xuất lịch sau khi apply
            - Cần điền numberOfSessions

            **Lưu ý:** Không còn field sessionDurationMinutes ở job post level.
            Khách hàng tự quyết định durationMinutes cho từng session trong trainingSessionRequests.

            **Ví dụ:**
            ```json
            [
              {
                "durationMinutes": 60,
                "scheduledTime": "2025-12-15 09:00:00"
              },
              {
                "durationMinutes": 90,
                "scheduledTime": "2025-12-17T09:00:00"
              }
            ]
            ```
            """,
            example =
                    "[{\"durationMinutes\": 60, \"scheduledTime\": \"2025-12-15 09:00:00\"}, {\"durationMinutes\": 90, \"scheduledTime\": \"2025-12-17 09:00:00\"}]")
    private List<capstone.dhop.site.dto.request.training.TrainingSessionRequest> trainingSessionRequests;

    @Schema(description = "ID khu vực (lấy từ GET /areas). Bắt buộc.", example = "1")
    private Long areaId;

    @Schema(description = "Địa chỉ chi tiết nơi tập", example = "123 Đường Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP.HCM")
    private String locationText;

    // ===== Expiration =====

    @Schema(
            description =
                    """
            Thời gian hết hạn job post (ISO-8601 format với timezone UTC).

            **Format:** yyyy-MM-ddTHH:mm:ssZ (ví dụ: 2025-02-08T00:00:00Z)

            **Mặc định:** Nếu không set, sẽ tự động set = 7 ngày kể từ thời điểm tạo job post.

            **Lưu ý:** Sau khi hết hạn, job post sẽ tự động chuyển sang status EXPIRED.
            """,
            example = "2025-02-08T00:00:00Z")
    private Instant expiresAt;

    // ===== CHOREOGRAPHER-specific fields =====

    @Schema(
            description = "Danh sách ID thể loại nhảy (bắt buộc, lấy từ GET /dance-types). Có thể chọn nhiều thể loại.",
            example = "[1, 2]")
    private List<Long> danceTypeIds;

    @Schema(
            description =
                    "ID mục tiêu booking (bắt buộc, lấy từ GET /booking-goals/active?providerType=CHOREOGRAPHER). Ví dụ: 1 = Tiệc cưới, 2 = Sự kiện công ty, 3 = Học tập",
            example = "1")
    private Long goalId;

    @Schema(description = "Số lượng học viên trong nhóm (tổng)", example = "15")
    private Integer numberOfStudents;

    @Schema(
            description =
                    """
            Số lượng học viên nam (optional).

            **Lưu ý:**
            - Nếu không nhập → Default = 0
            - Nếu nhập cả numberOfMaleStudents và numberOfFemaleStudents:
              → Hệ thống sẽ validate: numberOfStudents = numberOfMaleStudents + numberOfFemaleStudents
            - Giúp biên đạo chuẩn bị bài tập phù hợp với giới tính

            **Ví dụ:**
            - Nhóm 15 người: 8 nam + 7 nữ
            - Nhóm toàn nam: 10 nam + 0 nữ
            - Nhóm toàn nữ: 0 nam + 12 nữ
            """,
            example = "8")
    private Integer numberOfMaleStudents;

    @Schema(
            description =
                    """
            Số lượng học viên nữ (optional).

            **Lưu ý:**
            - Nếu không nhập → Default = 0
            - Phải nhập cùng với numberOfMaleStudents để có ý nghĩa
            - Validation: numberOfStudents = numberOfMaleStudents + numberOfFemaleStudents
            """,
            example = "7")
    private Integer numberOfFemaleStudents;

    @Schema(description = "Độ tuổi trung bình của học viên", example = "20")
    private Integer averageAge;

    @Schema(
            description =
                    """
            ID trình độ học viên (lấy từ GET /student-levels/active).

            **Lưu ý:** currentLevel sẽ tự động lấy từ studentLevel.getName() khi có studentLevelId.
            FE không cần và không thể gửi currentLevel trong payload.

            **Ví dụ:** 1 = Cơ bản, 2 = Trung bình, 3 = Nâng cao
            """,
            example = "1")
    private Long studentLevelId;

    @Schema(
            description =
                    """
            Giới tính học viên trong nhóm.

            **Các giá trị:**
            - `MALE`: Chỉ học viên nam
            - `FEMALE`: Chỉ học viên nữ
            - `BOTH`: Cả nam và nữ
            """,
            example = "BOTH",
            allowableValues = {"MALE", "FEMALE", "BOTH"})
    private String studentGender;

    @Schema(
            description = "Link tham khảo cho phong cách nhảy mong muốn (YouTube, TikTok, etc.)",
            example = "https://www.youtube.com/watch?v=dQw4w9WgXcQ")
    private String referenceLink;

    @Schema(
            description = "Danh sách link bài hát/video mong muốn (YouTube, Spotify, etc.)",
            example = "[\"https://www.youtube.com/watch?v=song1\", \"https://www.youtube.com/watch?v=song2\"]")
    private List<String> desiredSongLinks;
}
