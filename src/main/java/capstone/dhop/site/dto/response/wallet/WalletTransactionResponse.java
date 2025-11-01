package capstone.dhop.site.dto.response.wallet;

import capstone.dhop.site.model.WalletTransaction;
import capstone.dhop.site.model.enums.WalletTransactionType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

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

    public static WalletTransactionResponse from(WalletTransaction trans) {
        return WalletTransactionResponse.builder()
                .walletTransactionId(trans.getId())
                .amount(trans.getAmount())
                .description(trans.getDescription())
                .type(trans.getType())
                .orderCode(trans.getPayment() != null ? trans.getPayment().getOrderCode() : null)
                .status(trans.getStatus() != null ? trans.getStatus().getStatusName() : null)
                .createdAt(trans.getCreatedAt())
                .build();
    }
}
