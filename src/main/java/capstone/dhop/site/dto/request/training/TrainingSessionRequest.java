package capstone.dhop.site.dto.request.training;

import java.time.LocalDateTime;
import lombok.*;

@Builder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TrainingSessionRequest {
    private Integer durationMinutes;
    private LocalDateTime scheduledTime;
}
