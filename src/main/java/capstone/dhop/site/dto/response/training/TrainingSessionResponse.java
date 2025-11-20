package capstone.dhop.site.dto.response.training;

import capstone.dhop.site.dto.response.booking.BookingResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import capstone.dhop.site.model.TrainingSession;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainingSessionResponse {
    private Long id;
    private LocalDateTime scheduledTime;
    private Integer durationMinutes;
    private LocalDateTime endTime;
    private BigDecimal totalPrice;
    private Integer sessionNo;
    private String statusCode;
    private String statusName;
    private String feedback;
    private BookingResponse bookingResponse;
    public TrainingSessionResponse convertToTrainingSession(TrainingSession training) {
        return TrainingSessionResponse.builder()
                .id(training.getId())
                .scheduledTime(training.getScheduledTime())
                .durationMinutes(training.getDurationMinutes())
                .endTime(training.getScheduledTime().plusMinutes(training.getDurationMinutes()))
                .sessionNo(training.getSessionNo())
                .statusCode(training.getStatus().getStatusName())
                .statusName(training.getStatus().getDescription())
                .build();
    }
}
