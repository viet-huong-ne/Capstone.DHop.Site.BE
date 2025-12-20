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
 * Request DTO để tạo Job Post DANCER.
 *
 * <p><b>Dành cho:</b> USER (Customer) - Khách hàng đăng tin tìm nhóm nhảy
 *
 * <p><b>Mục đích:</b> Customer tạo job post để tìm nhóm nhảy phù hợp, sau đó các nhóm nhảy sẽ apply vào.
 *
 * <p><b>Luồng:</b>
 * <ol>
 *   <li>Customer tạo job post → Status = OPEN</li>
 *   <li>Các nhóm nhảy xem và apply vào job</li>
 *   <li>Customer xem danh sách ứng viên</li>
 *   <li>Customer chọn một ứng viên → Tạo booking PENDING</li>
 *   <li>Customer thanh toán → Booking ACTIVATED</li>
 * </ol>
 */
@Schema(description = """
        Request body để tạo Job Post mới cho DANCER.
        
        **Dành cho:** USER (Customer) - Khách hàng đăng tin tìm nhóm nhảy
        
        **Mục đích:** Tạo job post để tìm nhóm nhảy phù hợp, các nhóm nhảy sẽ apply vào job này.
        """)
public class DancerJobPostCreateRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự")
    @Schema(
            description = "Tiêu đề công việc (bắt buộc, tối đa 255 ký tự)",
            example = "Cần thuê nhóm nhảy K-pop cho đám cưới")
    private String title;

    @Size(max = 5000, message = "Mô tả không được vượt quá 5000 ký tự")
    @Schema(
            description = "Mô tả chi tiết công việc (tối đa 5000 ký tự)",
            example = "Cần nhóm nhảy 5-6 người, biểu diễn 3 bài K-pop tại tiệc cưới. Thời gian biểu diễn khoảng 15-20 phút. Yêu cầu có kinh nghiệm biểu diễn tại sự kiện.")
    private String description;

    @NotNull(message = "Giá đề xuất không được để trống")
    @DecimalMin(value = "0", message = "Giá đề xuất phải lớn hơn hoặc bằng 0")
    @Schema(
            description = "Giá đề xuất của khách hàng (VND, bắt buộc). Đây là giá tham khảo, provider có thể đề xuất giá khác khi apply.",
            example = "5000000")
    private BigDecimal expectedPrice;

    // ===== Schedule fields =====

    @Schema(
            description = """
            Ngày diễn ra sự kiện (bắt buộc cho DANCER job post).
            
            **Format:** yyyy-MM-dd (ví dụ: 2025-02-15)
            
            **Lưu ý:** Ngày phải là trong tương lai.
            """,
            example = "2025-02-15")
    private LocalDate eventDate;

    @Schema(
            description = """
            Giờ bắt đầu biểu diễn (bắt buộc cho DANCER job post).
            
            **Format:** HH:mm:ss (ví dụ: 18:00:00)
            
            **Lưu ý:** endTime phải sau startTime.
            """,
            example = "18:00:00")
    private LocalTime startTime;

    @Schema(
            description = """
            Giờ kết thúc biểu diễn (bắt buộc cho DANCER job post).
            
            **Format:** HH:mm:ss (ví dụ: 20:00:00)
            
            **Lưu ý:** endTime phải sau startTime.
            """,
            example = "20:00:00")
    private LocalTime endTime;

    // ===== Location =====

    @Schema(
            description = "ID khu vực (lấy từ GET /areas). Bắt buộc.",
            example = "1")
    private Long areaId;

    @Schema(
            description = "Địa chỉ chi tiết nơi diễn ra sự kiện",
            example = "123 Đường Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP.HCM")
    private String locationText;

    // ===== Expiration =====

    @Schema(
            description = """
            Thời gian hết hạn job post (ISO-8601 format với timezone UTC).
            
            **Format:** yyyy-MM-ddTHH:mm:ssZ (ví dụ: 2025-02-08T00:00:00Z)
            
            **Mặc định:** Nếu không set, sẽ tự động set = 7 ngày kể từ thời điểm tạo job post.
            
            **Lưu ý:** Sau khi hết hạn, job post sẽ tự động chuyển sang status EXPIRED.
            """,
            example = "2025-02-08T00:00:00Z")
    private Instant expiresAt;

    // ===== DANCER-specific fields =====

    @Schema(
            description = """
            ID mục tiêu booking (bắt buộc, lấy từ GET /booking-goals/active?providerType=DANCER).
            
            **Ví dụ:** 1 = Tiệc cưới, 2 = Sự kiện công ty, 3 = Tiệc sinh nhật, etc.
            
            **Lưu ý:** Chỉ cần truyền ID, không cần truyền toàn bộ nội dung của goal.
            """,
            example = "1")
    private Long goalId;

    @Schema(
            description = "Link tham khảo cho phong cách nhảy mong muốn (YouTube, TikTok, etc.)",
            example = "https://www.youtube.com/watch?v=dQw4w9WgXcQ")
    private String referenceLink;

    @Schema(
            description = "Danh sách ID thể loại nhảy (bắt buộc, lấy từ GET /dance-types). Có thể chọn nhiều thể loại.",
            example = "[1, 2]")
    private List<Long> danceTypeIds;

    @Schema(
            description = "Bài hát cụ thể muốn biểu diễn (nếu có)",
            example = "Dynamite - BTS")
    private String specificSong;

    @Schema(
            description = "Thời lượng biểu diễn dự kiến (phút)",
            example = "30")
    private Integer performanceDurationMinutes;

    @Schema(
            description = "Số lượng thành viên nhóm cần thuê",
            example = "5")
    private Integer numberOfPeople;

    @Schema(
            description = "Danh sách link bài hát mong muốn (YouTube, Spotify, etc.)",
            example = "[\"https://www.youtube.com/watch?v=song1\", \"https://www.youtube.com/watch?v=song2\"]")
    private List<String> desiredSongLinks;
}
