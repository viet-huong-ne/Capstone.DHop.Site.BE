package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JobPostCreateRequest {

    @NotBlank
    @Schema(example = "Nhảy khai trương cửa hàng", description = "Tiêu đề job")
    private String title;

    @Schema(
            example = "Cần nhóm nhảy 4 người, phong cách K-Pop, diễn 2 bài.",
            description = "Mô tả chi tiết yêu cầu")
    private String description;

    @NotBlank
    @Schema(
            example = "DANCER",
            description = "Đối tượng cung cấp dịch vụ: DANCER hoặc CHOREOGRAPHER")
    private String providerType;

    @NotNull
    @Schema(example = "6000000", description = "Giá khách hàng mong muốn (VNĐ)")
    private BigDecimal expectedPrice;

    // Dùng cho job DANCER
    @Schema(example = "2025-12-30", description = "Ngày diễn (job dancer)")
    private LocalDate eventDate;

    @Schema(example = "19:00", description = "Giờ bắt đầu (job dancer)")
    private LocalTime startTime;

    @Schema(example = "21:00", description = "Giờ kết thúc (job dancer)")
    private LocalTime endTime;

    // Dùng cho job CHOREOGRAPHER
    @Schema(example = "5", description = "Số buổi tập (job choreographer)")
    private Integer numberOfSessions;

    @Schema(example = "120", description = "Thời lượng mỗi buổi (phút) (job choreographer)")
    private Integer sessionDurationMinutes;

    @NotNull
    @Schema(example = "37", description = "ID khu vực (Area)")
    private Long areaId;

    @Schema(
            example = "Vincom Đồng Khởi, Q.1, TP.HCM",
            description = "Địa điểm cụ thể nơi diễn ra công việc")
    private String locationText;

    @Schema(
            example = "2025-12-25T23:59:59Z",
            description = "Thời điểm job hết hạn, auto đóng job",
            type = "string")
    private Instant expiresAt;
}

