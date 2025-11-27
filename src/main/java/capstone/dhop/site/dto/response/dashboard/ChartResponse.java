package capstone.dhop.site.dto.response.dashboard;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class ChartResponse {
    private LocalDate date;
    private Number value;
}