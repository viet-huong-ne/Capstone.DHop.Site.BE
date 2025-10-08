package capstone.dhop.site.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainningSessionResponse {
    private LocalDateTime scheduledTime;
    private Integer durationMinutes;
    private Integer sessionNo;
    private String statusName;
    private BookingResponse bookingResponse;
}
