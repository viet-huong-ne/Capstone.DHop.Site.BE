package capstone.dhop.site.dto.response.withdrawal;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZonedDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class WithdrawalResponse {

    private Long withdrawalId;

    private String avatar;

    private String name;

    private String email;

    private BigDecimal amount;

    private String description;

    private String status;

    private String processedBy;

    private String processedAt;

    private String note;

    private String bankAccount;
}
