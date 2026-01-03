package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response cho Job Post dành cho DANCER (Nhóm nhảy)")
public class DancerJobPostResponse {

    // ===== THÔNG TIN CƠ BẢN =====
    @Schema(description = "ID của job post", example = "1")
    private Long id;

    @Schema(description = "Tiêu đề công việc", example = "Cần thuê nhóm nhảy cho đám cưới")
    private String title;

    @Schema(description = "Mô tả chi tiết", example = "Cần nhóm nhảy 5 người...")
    private String description;

    @Schema(description = "Loại provider", example = "DANCER")
    private String providerType;

    @Schema(description = "Giá đề xuất của khách hàng", example = "5000000")
    private BigDecimal expectedPrice;

    // ===== LỊCH TRÌNH (DANCER) =====
    @Schema(description = "Ngày diễn ra sự kiện", example = "2025-01-15")
    private LocalDate eventDate;

    @Schema(description = "Giờ bắt đầu", example = "18:00:00")
    private LocalTime startTime;

    @Schema(description = "Giờ kết thúc", example = "20:00:00")
    private LocalTime endTime;

    // ===== ĐỊA ĐIỂM =====
    @Schema(description = "Thông tin khu vực")
    private AreaResponse area;

    @Schema(description = "Địa chỉ chi tiết", example = "123 Đường ABC, Quận 1")
    private String locationText;

    // ===== TRẠNG THÁI & METADATA =====
    @Schema(
            description = "Trạng thái job post",
            example = "OPEN",
            allowableValues = {"OPEN", "CLOSED", "DELETED_BY_CUSTOMER", "EXPIRED"})
    private String status;

    @Schema(
            description = "Thời gian hết hạn (format: dd-MM-yyyy HH:mm, timezone: Asia/Ho_Chi_Minh)",
            example = "08-02-2025 00:00")
    private String expiresAt;

    @Schema(description = "Thông tin người đăng")
    private UserResponse postedBy;

    @Schema(description = "Số lượng ứng viên đã apply", example = "5")
    private Integer applicationCount;

    @Schema(description = "Provider hiện tại có thể apply không (dựa trên schedule)", example = "true")
    private Boolean canApply;

    @Schema(
            description = "Lý do không thể apply (nếu canApply = false)",
            example = "Bạn đã có booking trong thời gian này")
    private String conflictReason;

    @Schema(description = "Provider hiện tại đã apply chưa", example = "false")
    private Boolean alreadyApplied;

    // ===== Goal (dùng chung cho cả DANCER và CHOREOGRAPHER) =====
    @Schema(description = "ID mục tiêu booking", example = "1")
    private Long goalId;

    @Schema(description = "Tên mục tiêu booking", example = "Tiệc cưới")
    private String goalName;

    @Schema(description = "Mô tả mục tiêu booking", example = "Biểu diễn tại tiệc cưới")
    private String goalDescription;

    // ===== FIELDS RIÊNG CHO DANCER =====

    @Schema(description = "Link tham khảo", example = "https://youtube.com/watch?v=example")
    private String referenceLink;

    @Schema(description = "Danh sách ID thể loại nhảy", example = "[1, 2, 3]")
    private List<Long> danceTypeIds;

    @Schema(description = "Danh sách tên thể loại nhảy", example = "[\"K-pop\", \"Hip-hop\", \"Jazz\"]")
    private List<String> danceTypeNames;

    @Schema(description = "Bài hát cụ thể", example = "Shape of You - Ed Sheeran")
    private String specificSong;

    @Schema(description = "Thời lượng biểu diễn phút", example = "30")
    private Integer performanceDurationMinutes;

    @Schema(description = "Loại booking (mặc định STANDARD_BOOKING cho job post)", example = "STANDARD_BOOKING")
    private String bookingType;

    @Schema(description = "Số lượng thành viên", example = "5")
    private Integer numberOfPeople;

    @Schema(description = "Danh sách link bài hát mong muốn")
    private List<String> desiredSongLinks;

    // ===== ACT ITEMS (Tiết mục) =====
    @Schema(description = "Danh sách các tiết mục (acts) trong buổi diễn")
    private List<ActItemResponse> actItems;

    @Schema(
            example = "15",
            description =
                    "Tổng thời lượng toàn bộ buổi diễn (phút), được tính bằng tổng durationMinutes của tất cả actItems")
    private Integer totalActDurationMinutes;

    // ===== TIMESTAMPS =====
    @Schema(
            description = "Thời gian tạo (format: dd-MM-yyyy HH:mm, timezone: Asia/Ho_Chi_Minh)",
            example = "01-01-2025 10:00")
    private String createdAt;

    @Schema(
            description = "Thời gian cập nhật (format: dd-MM-yyyy HH:mm, timezone: Asia/Ho_Chi_Minh)",
            example = "02-01-2025 15:00")
    private String updatedAt;
}
