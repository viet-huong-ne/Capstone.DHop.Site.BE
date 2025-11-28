package capstone.dhop.site.dto.response.booking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingConfirmCompletionResponse {
    private Long bookingId;
    private String statusCode;
    private String statusName;
    private Integer rating;
    private String comment;
    private String message;
}
