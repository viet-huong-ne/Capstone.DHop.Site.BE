package capstone.dhop.site.dto.request.training;

import static capstone.dhop.site.exception.ErrorConstant.DURATION_MIN_VALUE;

import capstone.dhop.site.dto.request.booking.FlexibleLocalDateTimeDeserializer;
import capstone.dhop.site.exception.ErrorKey;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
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
    @Min(value = 30)
    @ErrorKey({
        @ErrorKey.Mapping(constraint = NotNull.class, error = DURATION_MIN_VALUE),
        @ErrorKey.Mapping(constraint = Min.class, error = DURATION_MIN_VALUE)
    })
    @io.swagger.v3.oas.annotations.media.Schema(
            example = "120",
            description = "Thời lượng buổi tập (phút, tối thiểu 30 phút)")
    private Integer durationMinutes;

    @io.swagger.v3.oas.annotations.media.Schema(
            example = "2025-12-15 09:00:00",
            description = "Thời gian bắt đầu buổi tập (định dạng: yyyy-MM-dd HH:mm:ss)")
    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    private LocalDateTime scheduledTime;
}
