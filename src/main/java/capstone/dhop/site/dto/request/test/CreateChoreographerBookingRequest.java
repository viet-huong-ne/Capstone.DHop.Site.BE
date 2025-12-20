package capstone.dhop.site.dto.request.test;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateChoreographerBookingRequest {
    
    @NotNull(message = "Choreographer ID không được để trống")
    @Positive(message = "Choreographer ID phải là số dương")
    @Schema(example = "5", description = "ID của biên đạo")
    private Long choreographerId;
    
    /**
     * Format: "dd-MM-yyyy HH:mm:ss" (VN time)
     * Ví dụ: "27-12-2024 14:00:00"
     */
    @NotNull(message = "Thời gian buổi tập không được để trống")
    @NotBlank(message = "Thời gian buổi tập không được để trống")
    @Pattern(
        regexp = "^\\d{2}-\\d{2}-\\d{4} \\d{2}:\\d{2}:\\d{2}$",
        message = "Thời gian buổi tập phải có định dạng dd-MM-yyyy HH:mm:ss"
    )
    @Schema(example = "27-12-2024 14:00:00", description = "Thời gian buổi tập (định dạng: dd-MM-yyyy HH:mm:ss)")
    private String scheduledTime;

    @NotNull(message = "Thời lượng buổi tập không được để trống")
    @Positive(message = "Thời lượng buổi tập phải là số dương (phút)")
    @Schema(example = "120", description = "Thời lượng buổi tập (phút)")
    private Integer durationMinutes;
}
