package capstone.dhop.site.dto.response.wallet;

import capstone.dhop.site.model.enums.WalletTransactionType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class WalletTransactionResponse {

    private Long walletTransactionId;

    private WalletTransactionType type;

    private BigDecimal amount;

    private String description;

    private String orderCode;
}
