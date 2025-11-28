package capstone.dhop.site.dto.response.dancer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DancerCompleteWorkResponse {
    private Long bookingId;
    private String statusCode;
    private String statusName;
    private String message;
}
