package capstone.dhop.site.dto.request.complain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DenyComplainRequest {
    @Schema(example = "Khiếu nại không có cơ sở, bằng chứng không đủ", description = "Reason for denying the complaint")
    private String resolutionNote;
}
