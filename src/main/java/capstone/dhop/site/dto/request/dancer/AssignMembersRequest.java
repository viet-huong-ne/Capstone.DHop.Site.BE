package capstone.dhop.site.dto.request.dancer;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

/**
 * Request DTO cho API phân công members vào booking.
 *
 * <p><b>Lưu ý:</b> BookingId được truyền qua path parameter, không cần trong request body.
 */
@Getter
@Builder
public class AssignMembersRequest {
    // BookingId được truyền qua path parameter @PathVariable, không cần trong body

    @NotEmpty(message = "Crew IDs list cannot be empty")
    @Schema(example = "[1, 2, 3]", description = "List of crew member IDs to assign to this booking")
    private List<Long> crewIds;
}
