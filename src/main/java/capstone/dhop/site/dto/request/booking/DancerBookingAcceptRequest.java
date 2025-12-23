package capstone.dhop.site.dto.request.booking;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO để dancer accept booking và assign crew members
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DancerBookingAcceptRequest {

    @NotNull(message = "Booking ID không được để trống")
    private Long bookingId;

    @NotEmpty(message = "Danh sách crew members không được để trống")
    private List<Long> crewIds; // Danh sách ID của crew members được assign vào booking
}

