package capstone.dhop.site.dto.request.complain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApproveComplainRequest {

    @NotNull(message = "Complain ID is required")
    @Schema(example = "10", description = "ID of the complain")
    private Long complainId;

    @Schema(example = "Đã xác minh và chấp nhận khiếu nại", description = "Resolution note from staff")
    private String resolutionNote;
}
