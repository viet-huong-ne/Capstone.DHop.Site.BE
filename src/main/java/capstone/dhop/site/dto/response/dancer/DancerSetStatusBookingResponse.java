package capstone.dhop.site.dto.response.dancer;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DancerSetStatusBookingResponse {

    private Long bookingId;

    private Long dancerId;

    private String statusCode;
    private String statusName;
    private String message;
}
