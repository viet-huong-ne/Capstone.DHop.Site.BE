package capstone.dhop.site.dto.request.training;

import static capstone.dhop.site.exception.ErrorConstant.DURATION_MIN_VALUE;

import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.*;

@Builder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TrainingSessionRequest {
    @Min(value = 60)
    @ErrorKey({
        @ErrorKey.Mapping(constraint = NotNull.class, error = DURATION_MIN_VALUE),
        @ErrorKey.Mapping(constraint = Min.class, error = DURATION_MIN_VALUE)
    })
    private Integer durationMinutes;

    private LocalDateTime scheduledTime;

    private Long trainingSessionId;

    private  String status;
}
