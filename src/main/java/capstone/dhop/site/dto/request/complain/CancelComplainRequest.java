package capstone.dhop.site.dto.request.complain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CancelComplainRequest {

    @NotNull(message = "Booking ID is required")
    @Schema(example = "1", description = "ID of the booking")
    private Long bookingId;
}

