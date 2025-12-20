package capstone.dhop.site.dto.response.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response cho BookingGoal")
public class BookingGoalResponse {

    @Schema(description = "ID của goal", example = "1")
    private Long id;

    @Schema(description = "Tên mục tiêu", example = "Tiệc cưới")
    private String name;

    @Schema(description = "Mô tả chi tiết", example = "Biểu diễn tại tiệc cưới")
    private String description;

    @Schema(description = "Loại provider", example = "DANCER")
    private String providerType;

    @Schema(description = "Trạng thái active", example = "true")
    private Boolean isActive;

    @Schema(description = "Thời gian tạo", example = "2025-01-01T10:00:00Z")
    private String createdAt;

    @Schema(description = "Thời gian cập nhật", example = "2025-01-02T15:00:00Z")
    private String updatedAt;
}

