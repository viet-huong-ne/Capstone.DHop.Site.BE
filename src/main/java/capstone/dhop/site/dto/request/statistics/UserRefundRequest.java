package capstone.dhop.site.dto.request.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRefundRequest {
    private Long userId;
    private BigDecimal refundAmount;
}
