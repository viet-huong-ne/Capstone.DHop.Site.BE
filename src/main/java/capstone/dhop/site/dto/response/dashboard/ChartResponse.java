package capstone.dhop.site.dto.response.dashboard;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChartResponse {
    private LocalDate date;
    private Number value;

    // Additional fields for FE
    private String dateLabel; // "2024-01-15" hoặc "Tháng 1/2024"
    private String formattedValue; // "1,234,567" hoặc "1.2K"
    private String valueLabel; // "1,234,567 VND" hoặc "15 bookings"
    private String dayOfWeek; // "Monday", "Tuesday", etc.
    private Integer weekOfYear; // Tuần trong năm
    private Integer month; // Tháng (1-12)
    private Integer year; // Năm
}
