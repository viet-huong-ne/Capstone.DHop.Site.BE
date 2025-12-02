package capstone.dhop.site.dto.request.dancer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DancerSetStatusBookingRequest {

    @Schema(example = "123", description = "ID của booking")
    private Long bookingId;

    @Schema(example = "16", description = "ID của dancer")
    private Long dancerId;
}
