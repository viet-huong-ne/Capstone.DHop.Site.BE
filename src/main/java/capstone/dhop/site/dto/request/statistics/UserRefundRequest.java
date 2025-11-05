package capstone.dhop.site.dto.request.statistics;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRefundRequest {
    private Long userId;
    private BigDecimal refundAmount;
}
