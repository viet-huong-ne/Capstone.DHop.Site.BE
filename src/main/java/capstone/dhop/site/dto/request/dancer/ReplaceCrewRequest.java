package capstone.dhop.site.dto.request.dancer;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO cho API thay thế crew trong booking
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReplaceCrewRequest {
    @NotNull(message = "Booking ID không được để trống")
    private Long bookingId;
    
    @NotNull(message = "Danh sách crew ID cũ không được để trống")
    private List<Long> oldCrewIds; // Danh sách crew ID cần thay thế
    
    @NotNull(message = "Danh sách crew ID mới không được để trống")
    private List<Long> newCrewIds; // Danh sách crew ID mới để thay thế
    
    private String reason; // Lý do thay thế (optional)
}

