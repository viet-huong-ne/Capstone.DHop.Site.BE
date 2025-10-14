package capstone.dhop.site.dto.request.training;

import lombok.*;

import java.time.LocalDateTime;
@Builder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TrainingSessionRequest {
    private Integer durationMinutes;
    private LocalDateTime scheduledTime;
}
