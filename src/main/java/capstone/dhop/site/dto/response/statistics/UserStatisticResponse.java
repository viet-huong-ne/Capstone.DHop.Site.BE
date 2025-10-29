package capstone.dhop.site.dto.response.statistics;

import capstone.dhop.site.dto.request.statistics.UserRefundRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographyResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserStatisticResponse {
    private Integer bookingTotal;
    private Integer userTotal;
    private BigDecimal revenueTotal; //
    private BigDecimal revenueInMonth;
    private UserRefundRequest userRefundRequest; //
    private List<ChoreographyResponse> choreographyResponses;
    private List<DancerResponse> dancerResponses;
    private List<UserResponse> userResponses;
}
