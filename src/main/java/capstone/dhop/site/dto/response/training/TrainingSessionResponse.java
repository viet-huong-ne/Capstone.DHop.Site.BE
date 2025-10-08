package capstone.dhop.site.dto.response.training;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrainingSessionResponse {
    private LocalDateTime scheduledTime;
    private Integer duration;
}
