package capstone.dhop.site.dto.request.test;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SetDateTimeRequest {
    /**
     * Format: "dd-MM-yyyy HH:mm:ss" (VN time)
     * Ví dụ: "25-12-2024 14:30:00"
     */
    private String dateTime;
}

