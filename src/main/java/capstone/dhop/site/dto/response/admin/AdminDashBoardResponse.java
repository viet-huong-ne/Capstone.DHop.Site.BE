package capstone.dhop.site.dto.response.admin;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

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
