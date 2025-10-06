package capstone.dhop.site.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class TrainningSessionResponse {
    private LocalDateTime scheduledTime;
    private Integer durationMinutes;
}
