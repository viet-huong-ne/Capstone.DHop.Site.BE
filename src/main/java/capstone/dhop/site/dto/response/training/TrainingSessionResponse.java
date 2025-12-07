package capstone.dhop.site.dto.response.training;

import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.util.DateTimeUtils;
import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainingSessionResponse {
    private Long id;
    private String scheduledTime;
    private Integer durationMinutes;
    private String endTime;
    private BigDecimal totalPrice;
    private Integer sessionNo;
    private String statusCode;
    private String statusName;
    private String feedback;
    private BookingResponse bookingResponse;

    public TrainingSessionResponse convertToTrainingSession(TrainingSession training) {
        return TrainingSessionResponse.builder()
                .id(training.getId())
                .scheduledTime(DateTimeUtils.format(training.getScheduledTime()))
                .durationMinutes(training.getDurationMinutes())
                .endTime(DateTimeUtils.format(training.getScheduledTime().plusMinutes(training.getDurationMinutes())))
                .sessionNo(training.getSessionNo())
                .statusCode(training.getStatus().getStatusName())
                .statusName(training.getStatus().getDescription())
                .build();
    }
}
