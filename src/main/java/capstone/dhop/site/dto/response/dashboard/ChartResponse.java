package capstone.dhop.site.dto.response.dashboard;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChartResponse {
    private LocalDate date;
    private Number value;
}
