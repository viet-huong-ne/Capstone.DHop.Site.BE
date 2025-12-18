package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JobApplicationCreateRequest {

    @Schema(
            example = "Nhóm em đã diễn nhiều show khai trương tương tự, đảm bảo chất lượng.",
            description = "Ghi chú kèm theo khi apply")
    private String coverNote;
}

