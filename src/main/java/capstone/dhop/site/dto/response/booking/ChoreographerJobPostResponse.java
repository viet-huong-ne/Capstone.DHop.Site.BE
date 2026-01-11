package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response cho Job Post dành cho CHOREOGRAPHER (Biên đạo)")
public class ChoreographerJobPostResponse {

    // ===== THÔNG TIN CƠ BẢN =====
    @Schema(description = "ID của job post", example = "1")
    private Long id;

    @Schema(description = "Tiêu đề công việc", example = "Cần biên đạo dạy nhóm nhảy cơ bản")
    private String title;

    @Schema(description = "Mô tả chi tiết")
    private String description;

    @Schema(description = "Loại provider", example = "CHOREOGRAPHER")
    private String providerType;

    @Schema(description = "Giá đề xuất của khách hàng", example = "5000000")
    private BigDecimal expectedPrice;

    // ===== LỊCH TRÌNH (CHOREOGRAPHER) =====
    @Schema(description = "Số buổi tập", example = "10")
    private Integer numberOfSessions;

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

    // ===== FIELDS RIÊNG CHO CHOREOGRAPHER =====
    @Schema(description = "Danh sách ID thể loại nhảy", example = "[1, 2, 3]")
    private List<Long> danceTypeIds;

    @Schema(description = "Danh sách tên thể loại nhảy", example = "[\"K-pop\", \"Hip-hop\", \"Jazz\"]")
    private List<String> danceTypeNames;

    @Schema(description = "ID mục tiêu", example = "1")
    private Long goalId;

    @Schema(description = "Tên mục tiêu", example = "Tiệc cưới")
    private String goalName;

    @Schema(description = "Mô tả mục tiêu", example = "Biểu diễn tại tiệc cưới")
    private String goalDescription;

    @Schema(description = "Số lượng học viên tổng", example = "15")
    private Integer numberOfStudents;

    @Schema(description = "Số lượng học viên nam", example = "8")
    private Integer numberOfMaleStudents;

    @Schema(description = "Số lượng học viên nữ", example = "7")
    private Integer numberOfFemaleStudents;

    @Schema(description = "Độ tuổi trung bình", example = "20")
    private Integer averageAge;

    @Schema(description = "ID trình độ học viên", example = "3")
    private Long studentLevelId;

    @Schema(description = "Tên trình độ học viên", example = "Cơ bản")
    private String studentLevelName;

    @Schema(
            description = "Mô tả chi tiết về trình độ học viên",
            example = "Học viên đã có kiến thức cơ bản về nhảy, có thể thực hiện các động tác đơn giản")
    private String studentLevelDescription;

    @Schema(description = "Giới tính học viên", example = "BOTH")
    private String studentGender;

    @Schema(
            description = "Link tham khảo cho phong cách nhảy mong muốn",
            example = "https://www.youtube.com/watch?v=dQw4w9WgXcQ")
    private String referenceLink;

    @Schema(
            description = "Danh sách link bài hát/video mong muốn",
            example = "[\"https://www.youtube.com/watch?v=song1\"]")
    private List<String> desiredSongLinks;

    @Schema(
            description =
                    """
            Danh sách các buổi tập dự kiến với ngày giờ cụ thể (nếu có).

            **Chỉ có khi khách hàng đã chỉ định lịch cụ thể khi tạo job post.**

            **Mỗi session bao gồm:**
            - `scheduledTime`: Thời gian bắt đầu (format: dd-MM-yyyy HH:mm, timezone: Asia/Ho_Chi_Minh)
            - `durationMinutes`: Thời lượng buổi tập (phút)
            - `endTime`: Thời gian kết thúc (format: dd-MM-yyyy HH:mm, tự động tính)
            - `sessionNo`: Số thứ tự buổi tập (1, 2, 3, ...)

            **Ví dụ:**
            ```json
            [
              {
                "scheduledTime": "15-12-2025 09:00",
                "durationMinutes": 120,
                "endTime": "15-12-2025 11:00",
                "sessionNo": 1
              }
            ]
            ```
            """,
            example =
                    "[{\"scheduledTime\": \"15-12-2025 09:00\", \"durationMinutes\": 120, \"endTime\": \"15-12-2025 11:00\", \"sessionNo\": 1}]")
    private List<capstone.dhop.site.dto.response.training.TrainingSessionResponse> trainingSessions;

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
