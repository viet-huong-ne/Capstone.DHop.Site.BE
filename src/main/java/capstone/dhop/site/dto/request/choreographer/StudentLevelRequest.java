package capstone.dhop.site.dto.request.choreographer;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StudentLevelRequest {
    @NotBlank(message = "Tên trình độ không được để trống")
    @Schema(example = "Chưa biết gì", description = "Tên trình độ")
    private String name;

    @Schema(example = "Học viên chưa có kinh nghiệm nhảy", description = "Mô tả trình độ")
    private String description;
}

