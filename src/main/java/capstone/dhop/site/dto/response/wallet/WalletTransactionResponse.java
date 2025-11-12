package capstone.dhop.site.dto.response.wallet;

import capstone.dhop.site.model.WalletTransaction;
import capstone.dhop.site.model.enums.WalletTransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class WalletTransactionResponse {

    private Long walletTransactionId;

    private WalletTransactionType type;

    private BigDecimal amount;

    private String description;

    private String orderCode;

    private Instant createdAt;

    private String status;
}
