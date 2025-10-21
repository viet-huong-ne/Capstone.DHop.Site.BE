package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.response.wallet.WalletTransactionResponse;
import java.util.List;

public interface WalletService {
    ResponseData depositMoneyIntoWallet(String payOsStatus, Long orderCode);

    ResponseData getWalletBalance();

    List<WalletTransactionResponse> getWalletTransactionHistory();
}
