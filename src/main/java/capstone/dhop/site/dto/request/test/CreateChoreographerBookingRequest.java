package capstone.dhop.site.dto.request.test;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateChoreographerBookingRequest {
    private Long choreographerId;
    /**
     * Format: "dd-MM-yyyy HH:mm:ss" (VN time)
     * Ví dụ: "27-12-2024 14:00:00"
     */
    private String scheduledTime;

    private Integer durationMinutes;
}
