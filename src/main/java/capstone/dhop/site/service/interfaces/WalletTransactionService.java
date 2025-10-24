package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.wallet.WalletTransactionResponse;
import java.util.List;

public interface WalletTransactionService {
    List<WalletTransactionResponse> getWalletTransactionHistory();

    WalletTransactionResponse getWalletTransactionHistoryById(Long id);
}
