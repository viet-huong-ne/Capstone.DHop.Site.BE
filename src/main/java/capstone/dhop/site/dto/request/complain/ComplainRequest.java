package capstone.dhop.site.dto.request.complain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ComplainRequest {

    @Schema(example = "Truyền lí do khiếu nại")
    private String content;

    private Long bookingId;

}
