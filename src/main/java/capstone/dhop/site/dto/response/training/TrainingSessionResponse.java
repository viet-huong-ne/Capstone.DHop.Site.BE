package capstone.dhop.site.dto.response.training;

import capstone.dhop.site.dto.response.booking.BookingResponse;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainingSessionResponse {
    private Long id;
    private LocalDateTime scheduledTime;
    private Integer durationMinutes;
    private Integer sessionNo;
    private String statusName;
    private BookingResponse bookingResponse;
}
