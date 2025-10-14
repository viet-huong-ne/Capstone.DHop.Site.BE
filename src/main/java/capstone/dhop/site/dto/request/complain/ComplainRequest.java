package capstone.dhop.site.dto.request.complain;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ComplainRequest {

    private String content;

    private Integer bookingId;

}
