package capstone.dhop.site.dto.response.admin;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminDashBoardResponse {
    private Long feedBackTotal;
    private Long bookingTotal;
    private Long usersTotal;
    private BigDecimal revenueTotal;
    private Long userRefundRequest;
    private Long userWithdrawalRequest;
    private Long dancerTotal;
    private Long choreographerTotal;
    private Long customerTotal;
}
