package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request body để tạo/cập nhật BookingGoal (chỉ STAFF/ADMIN)")
public class BookingGoalRequest {

    @NotBlank(message = "Tên mục tiêu không được để trống")
    @Size(max = 255, message = "Tên mục tiêu không được vượt quá 255 ký tự")
    @Schema(description = "Tên mục tiêu", example = "Tiệc cưới", required = true)
    private String name;

    @Size(max = 2000, message = "Mô tả không được vượt quá 2000 ký tự")
    @Schema(description = "Mô tả chi tiết", example = "Biểu diễn tại tiệc cưới")
    private String description;

    @NotNull(message = "Loại provider không được để trống")
    @Schema(
            description = "Loại provider",
            example = "DANCER",
            allowableValues = {"DANCER", "CHOREOGRAPHER"},
            required = true)
    private String providerType;

    @Schema(description = "Trạng thái active", example = "true")
    private Boolean isActive;
}

