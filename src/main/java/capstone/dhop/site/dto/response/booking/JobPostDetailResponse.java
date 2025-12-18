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
@Schema(description = "Response chi tiết cho Job Post (bao gồm danh sách ứng viên)")
public class JobPostDetailResponse {

    @Schema(description = "ID của job post", example = "1")
    private Long id;

    @Schema(description = "Tiêu đề công việc", example = "Cần thuê nhóm nhảy cho đám cưới")
    private String title;

    @Schema(description = "Mô tả chi tiết")
    private String description;

    @Schema(description = "Loại provider", example = "DANCER")
    private String providerType;

    @Schema(description = "Giá đề xuất của khách hàng", example = "5000000")
    private BigDecimal expectedPrice;

    // ===== Schedule =====

    @Schema(description = "Ngày diễn ra sự kiện")
    private LocalDate eventDate;

    @Schema(description = "Giờ bắt đầu")
    private LocalTime startTime;

    @Schema(description = "Giờ kết thúc")
    private LocalTime endTime;

    @Schema(description = "Số buổi tập")
    private Integer numberOfSessions;

    @Schema(description = "Thời lượng mỗi buổi (phút)")
    private Integer sessionDurationMinutes;

    // ===== Location =====

    @Schema(description = "Thông tin khu vực")
    private AreaResponse area;

    @Schema(description = "Địa chỉ chi tiết")
    private String locationText;

    // ===== Status & Metadata =====

    @Schema(description = "Trạng thái job", example = "OPEN")
    private String status;

    @Schema(description = "Thời gian hết hạn")
    private String expiresAt;

    @Schema(description = "Thông tin người đăng")
    private UserResponse postedBy;

    // ===== Applications =====

    @Schema(description = "Danh sách ứng viên")
    private List<JobApplicationResponse> applications;

    @Schema(description = "Số lượng ứng viên", example = "5")
    private Integer applicationCount;

    // ===== Timestamps =====

    @Schema(description = "Thời gian tạo")
    private String createdAt;

    @Schema(description = "Thời gian cập nhật")
    private String updatedAt;
}

