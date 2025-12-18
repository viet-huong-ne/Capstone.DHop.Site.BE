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
public class ChoreographerGoalRequest {
    @NotBlank(message = "Tên mục tiêu không được để trống")
    @Schema(example = "Dựng bài cho sự kiện", description = "Tên mục tiêu")
    private String name;

    @Schema(example = "Dựng bài cho đám cưới, year end party", description = "Mô tả mục tiêu")
    private String description;
}

