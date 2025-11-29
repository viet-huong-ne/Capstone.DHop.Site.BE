package capstone.dhop.site.dto.response.admin;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SettlePlatformFeesResponse {
    private BigDecimal totalAmountSettled;
    private Integer numberOfStaffSettled;
    private String message;
}

