package capstone.dhop.site.dto.response.platform;

import capstone.dhop.site.model.enums.WalletTransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PlatformWalletTransactionResponse {
    private Long transactionId;
    private WalletTransactionType type;
    private BigDecimal amount;
    private String description;
    private Instant createdAt;
    private String status;
    private Long bookingId;
}


