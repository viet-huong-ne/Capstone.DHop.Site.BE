package capstone.dhop.site.dto.response.dashboard;

import lombok.*;

import java.time.LocalDate;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserGrowthDTO {
    private Map<LocalDate, Long> dailyGrowth;
    private Long totalNewUsers;
}
