package capstone.dhop.site.dto.request.complain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApproveComplainRequest {
    @Schema(example = "Đã xác minh và chấp nhận khiếu nại", description = "Resolution note from staff")
    private String resolutionNote;
}
