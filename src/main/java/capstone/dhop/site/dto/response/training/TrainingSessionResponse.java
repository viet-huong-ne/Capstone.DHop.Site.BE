package capstone.dhop.site.dto.response.training;

import capstone.dhop.site.dto.response.booking.BookingResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
    private String statusName;
    private BookingResponse bookingResponse;
}
