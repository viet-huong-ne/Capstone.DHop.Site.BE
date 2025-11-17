package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.response.wallet.WalletTransactionResponse;
import java.util.List;

public interface WalletTransactionService {
    PageResponse<List<WalletTransactionResponse>> getWalletTransactionHistory(int pageNo, int pageSize);


    WalletTransactionResponse getWalletTransactionHistoryById(Long id);
}
