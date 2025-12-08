package capstone.dhop.site.dto.request.test;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDancerBookingRequest {
    private Long dancerId;
    /**
     * Format: "dd-MM-yyyy HH:mm:ss" (VN time)
     * Ví dụ: "27-12-2024 14:00:00"
     */
    private String startTime;
    /**
     * Format: "dd-MM-yyyy HH:mm:ss" (VN time)
     * Ví dụ: "27-12-2024 16:00:00"
     */
    private String endTime;
}

