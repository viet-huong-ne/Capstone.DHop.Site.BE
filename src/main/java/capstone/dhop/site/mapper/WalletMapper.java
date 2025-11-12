package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.wallet.WalletTransactionResponse;
import capstone.dhop.site.model.WalletTransaction;
import org.springframework.stereotype.Component;

@Component
public class WalletMapper {
    public static WalletTransactionResponse build(WalletTransaction trans) {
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
