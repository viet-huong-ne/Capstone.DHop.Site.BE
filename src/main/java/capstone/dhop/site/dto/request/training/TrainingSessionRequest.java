package capstone.dhop.site.dto.request.training;

import java.time.LocalDateTime;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import static capstone.dhop.site.exception.ErrorConstant.DURATION_MIN_VALUE;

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
}
