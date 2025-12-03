package capstone.dhop.site.dto.request.dancer;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DancerCompleteWorkRequest {
    @NotNull(message = "Booking ID không được để trống")
    @Schema(example = "1", description = "ID của booking cần hoàn thành")
    private Long bookingId;
}
