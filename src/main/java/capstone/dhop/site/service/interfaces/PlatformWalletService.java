package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.response.platform.PlatformWalletSummaryResponse;
import capstone.dhop.site.dto.response.platform.PlatformWalletTransactionResponse;
import java.util.List;

public interface PlatformWalletService {

    PlatformWalletSummaryResponse getPlatformWalletSummary(int recentLimit);

    PageResponse<List<PlatformWalletTransactionResponse>> getPlatformWalletTransactions(int pageNo, int pageSize);
}


