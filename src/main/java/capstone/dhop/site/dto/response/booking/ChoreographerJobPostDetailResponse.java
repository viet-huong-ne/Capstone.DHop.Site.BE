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
@Schema(description = "Response chi tiết cho Job Post CHOREOGRAPHER (bao gồm danh sách ứng viên)")
public class ChoreographerJobPostDetailResponse {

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
    @Schema(description = "Số buổi tập")
    private Integer numberOfSessions;

    @Schema(description = "Thời lượng mỗi buổi (phút)")
    private Integer sessionDurationMinutes;

    // ===== ĐỊA ĐIỂM =====
    @Schema(description = "Thông tin khu vực")
    private AreaResponse area;

    @Schema(description = "Địa chỉ chi tiết")
    private String locationText;

    // ===== TRẠNG THÁI & METADATA =====
    @Schema(description = "Trạng thái job", example = "OPEN")
    private String status;

    @Schema(description = "Thời gian hết hạn")
    private String expiresAt;

    @Schema(description = "Thông tin người đăng")
    private UserResponse postedBy;

    // ===== APPLICATIONS =====
    @Schema(description = "Danh sách ứng viên")
    private List<JobApplicationResponse> applications;

    @Schema(description = "Số lượng ứng viên", example = "5")
    private Integer applicationCount;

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

    @Schema(description = "Số lượng học viên", example = "15")
    private Integer numberOfStudents;

    @Schema(description = "Độ tuổi trung bình", example = "20")
    private Integer averageAge;

    @Schema(description = "ID trình độ học viên", example = "3")
    private Long studentLevelId;

    @Schema(description = "Tên trình độ học viên", example = "Cơ bản")
    private String studentLevelName;

    @Schema(description = "Trình độ hiện tại", example = "BEGINNER")
    private String currentLevel;

    @Schema(description = "Giới tính học viên", example = "MIXED")
    private String studentGender;

    @Schema(description = "Loại địa điểm", example = "STUDIO")
    private String locationType;

    // ===== TIMESTAMPS =====
    @Schema(description = "Thời gian tạo")
    private String createdAt;

    @Schema(description = "Thời gian cập nhật")
    private String updatedAt;
}
