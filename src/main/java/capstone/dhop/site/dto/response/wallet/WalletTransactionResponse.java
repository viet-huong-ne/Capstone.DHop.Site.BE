package capstone.dhop.site.dto.response.wallet;

import capstone.dhop.site.model.WalletTransaction;
import capstone.dhop.site.model.enums.WalletTransactionType;
import java.math.BigDecimal;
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

    public static WalletTransactionResponse from(WalletTransaction trans) {
        return WalletTransactionResponse.builder()
                .walletTransactionId(trans.getId())
                .amount(trans.getAmount())
                .description(trans.getDescription())
                .type(trans.getType())
                .orderCode(trans.getPayment().getOrderCode())
                .build();
    }
}
