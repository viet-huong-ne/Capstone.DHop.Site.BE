package capstone.dhop.site.dto.request.complain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DenyComplainRequest {

    @NotNull(message = "Complain ID is required")
    @Schema(example = "10", description = "ID of the complain")
    private Long complainId;

    @Schema(example = "Khiếu nại không có cơ sở, bằng chứng không đủ", description = "Reason for denying the complaint")
    private String resolutionNote;
}
