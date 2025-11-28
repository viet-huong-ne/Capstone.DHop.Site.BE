package capstone.dhop.site.dto.request.dancer;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AssignMembersRequest {

    @NotNull(message = "Booking ID is required")
    @Schema(example = "1", description = "ID of the booking")
    private Long bookingId;

    @NotEmpty(message = "Crew IDs list cannot be empty")
    @Schema(example = "[1, 2, 3]", description = "List of crew member IDs to assign to this booking")
    private List<Long> crewIds;
}

