package capstone.dhop.site.dto.request.dancer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DancerSetStatusBookingRequest {

    @Schema(example = "Cần bookingId")
    private Long bookingId;

    @Schema(example = "Cần dancerId")
    private Long dancerId;

}
