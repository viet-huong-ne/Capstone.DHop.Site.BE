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
public class CreateDancerBookingRequest {
    
    @NotNull(message = "Dancer ID không được để trống")
    @Positive(message = "Dancer ID phải là số dương")
    @Schema(example = "16", description = "ID của dancer/nhóm nhảy")
    private Long dancerId;
    
    /**
     * Format: "dd-MM-yyyy HH:mm:ss" (VN time)
     * Ví dụ: "27-12-2024 14:00:00"
     */
    @NotNull(message = "Thời gian bắt đầu không được để trống")
    @NotBlank(message = "Thời gian bắt đầu không được để trống")
    @Pattern(
        regexp = "^\\d{2}-\\d{2}-\\d{4} \\d{2}:\\d{2}:\\d{2}$",
        message = "Thời gian bắt đầu phải có định dạng dd-MM-yyyy HH:mm:ss"
    )
    @Schema(example = "27-12-2024 14:00:00", description = "Thời gian bắt đầu (định dạng: dd-MM-yyyy HH:mm:ss)")
    private String startTime;
    
    /**
     * Format: "dd-MM-yyyy HH:mm:ss" (VN time)
     * Ví dụ: "27-12-2024 16:00:00"
     */
    @NotNull(message = "Thời gian kết thúc không được để trống")
    @NotBlank(message = "Thời gian kết thúc không được để trống")
    @Pattern(
        regexp = "^\\d{2}-\\d{2}-\\d{4} \\d{2}:\\d{2}:\\d{2}$",
        message = "Thời gian kết thúc phải có định dạng dd-MM-yyyy HH:mm:ss"
    )
    @Schema(example = "27-12-2024 16:00:00", description = "Thời gian kết thúc (định dạng: dd-MM-yyyy HH:mm:ss)")
    private String endTime;
}
