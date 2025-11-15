package capstone.dhop.site.dto.response.dancer;

import lombok.Getter;
import lombok.Setter;
import lombok.Builder;

@Getter
@Setter
@Builder
public class DancerSetStatusBookingResponse {

    private Long bookingId;

    private Long dancerId;

    private String status;



}
