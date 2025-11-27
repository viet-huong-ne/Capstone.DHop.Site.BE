package capstone.dhop.site.dto.request.complain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApproveComplainRequest {

    @NotNull(message = "Booking ID is required")
    @Schema(example = "1", description = "ID of the booking")
    private Long bookingId;

    @Schema(example = "Đã xác minh và chấp nhận khiếu nại", description = "Resolution note from staff")
    private String resolutionNote;
}

