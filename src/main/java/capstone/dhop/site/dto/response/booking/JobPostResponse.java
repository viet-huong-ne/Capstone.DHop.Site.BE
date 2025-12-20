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
@Schema(description = "Response cho Job Post")
public class JobPostResponse {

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

    // ===== Schedule =====

    @Schema(description = "Ngày diễn ra sự kiện", example = "2025-01-15")
    private LocalDate eventDate;

    @Schema(description = "Giờ bắt đầu", example = "18:00:00")
    private LocalTime startTime;

    @Schema(description = "Giờ kết thúc", example = "20:00:00")
    private LocalTime endTime;

    @Schema(description = "Số buổi tập", example = "10")
    private Integer numberOfSessions;

    @Schema(description = "Thời lượng mỗi buổi (phút)", example = "90")
    private Integer sessionDurationMinutes;

    // ===== Location =====

    @Schema(description = "Thông tin khu vực")
    private AreaResponse area;

    @Schema(description = "Địa chỉ chi tiết", example = "123 Đường ABC, Quận 1")
    private String locationText;

    // ===== Status & Metadata =====

    @Schema(description = "Trạng thái job", example = "OPEN")
    private String status;

    @Schema(description = "Thời gian hết hạn", example = "2025-01-10T00:00:00Z")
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

    // ===== DANCER-specific fields =====

    @Schema(description = "Loại sự kiện (DANCER)", example = "WEDDING_PERFORMANCE")
    private String eventType;

    @Schema(description = "Link tham khảo (DANCER)", example = "https://youtube.com/watch?v=example")
    private String referenceLink;

    @Schema(
            description = "Danh sách ID thể loại nhảy (dùng chung cho cả DANCER và CHOREOGRAPHER)",
            example = "[1, 2, 3]")
    private List<Long> danceTypeIds;

    @Schema(
            description = "Danh sách tên thể loại nhảy (dùng chung cho cả DANCER và CHOREOGRAPHER)",
            example = "[\"K-pop\", \"Hip-hop\", \"Jazz\"]")
    private List<String> danceTypeNames;

    @Schema(description = "Bài hát cụ thể (DANCER)", example = "Shape of You - Ed Sheeran")
    private String specificSong;

    @Schema(description = "Thời lượng biểu diễn phút (DANCER)", example = "30")
    private Integer performanceDurationMinutes;

    @Schema(description = "Loại booking (DANCER)", example = "STANDARD_BOOKING")
    private String bookingType;

    @Schema(description = "Số lượng thành viên (DANCER)", example = "5")
    private Integer numberOfPeople;

    @Schema(description = "Danh sách link bài hát mong muốn (DANCER)")
    private List<String> desiredSongLinks;

    // ===== CHOREOGRAPHER-specific fields =====

    @Schema(description = "ID mục tiêu (CHOREOGRAPHER)", example = "1")
    private Long goalId;

    @Schema(description = "Tên mục tiêu (CHOREOGRAPHER)", example = "EVENT_CHOREOGRAPHY")
    private String goalName;

    @Schema(description = "Mô tả mục tiêu (CHOREOGRAPHER)", example = "Dựng bài cho sự kiện")
    private String goalDescription;

    // scheduleType đã bị deprecated và không còn được sử dụng

    @Schema(description = "Số lượng học viên (CHOREOGRAPHER)", example = "15")
    private Integer numberOfStudents;

    @Schema(description = "Độ tuổi trung bình (CHOREOGRAPHER)", example = "20")
    private Integer averageAge;

    @Schema(description = "ID trình độ học viên (CHOREOGRAPHER)", example = "3")
    private Long studentLevelId;

    @Schema(description = "Tên trình độ học viên (CHOREOGRAPHER)", example = "BEGINNER")
    private String studentLevelName;

    @Schema(description = "Trình độ hiện tại (CHOREOGRAPHER)", example = "BEGINNER")
    private String currentLevel;

    @Schema(description = "Giới tính học viên (CHOREOGRAPHER)", example = "MIXED")
    private String studentGender;

    @Schema(description = "Loại địa điểm (CHOREOGRAPHER)", example = "STUDIO")
    private String locationType;

    // ===== Timestamps =====

    @Schema(description = "Thời gian tạo", example = "2025-01-01T10:00:00Z")
    private String createdAt;

    @Schema(description = "Thời gian cập nhật", example = "2025-01-02T15:00:00Z")
    private String updatedAt;
}
