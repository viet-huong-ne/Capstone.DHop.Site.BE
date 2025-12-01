package capstone.dhop.site.dto.response.platform;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PlatformWalletSummaryResponse {
    private BigDecimal balance;
    private Instant updatedAt;
    @Builder.Default
    private List<PlatformWalletTransactionResponse> recentTransactions = List.of();
}


