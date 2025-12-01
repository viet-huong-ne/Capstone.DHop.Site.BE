package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.response.platform.PlatformWalletSummaryResponse;
import capstone.dhop.site.dto.response.platform.PlatformWalletTransactionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.PlatformWallet;
import capstone.dhop.site.model.WalletTransaction;
import capstone.dhop.site.repository.PlatformWalletRepository;
import capstone.dhop.site.repository.WalletTransactionRepository;
import capstone.dhop.site.service.interfaces.PlatformWalletService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
class PlatformWalletServiceImpl implements PlatformWalletService {

    private final PlatformWalletRepository platformWalletRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    @Override
    public PlatformWalletSummaryResponse getPlatformWalletSummary(int recentLimit) {
        PlatformWallet platformWallet = getPlatformWallet();
        int limit = recentLimit <= 0 ? 5 : recentLimit;
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<WalletTransaction> recentTransactionsPage =
                walletTransactionRepository.findAllByPlatformWallet_IdOrderByCreatedAtDesc(
                        platformWallet.getId(), pageable);

        List<PlatformWalletTransactionResponse> recentTransactions =
                recentTransactionsPage.stream().map(this::mapTransaction).collect(Collectors.toList());

        return PlatformWalletSummaryResponse.builder()
                .balance(platformWallet.getBalance())
                .updatedAt(platformWallet.getUpdatedAt())
                .recentTransactions(recentTransactions)
                .build();
    }

    @Override
    public PageResponse<List<PlatformWalletTransactionResponse>> getPlatformWalletTransactions(
            int pageNo, int pageSize) {
        PlatformWallet platformWallet = getPlatformWallet();
        int currentPage = Math.max(pageNo, 1) - 1;
        int size = Math.max(pageSize, 1);
        Pageable pageable = PageRequest.of(currentPage, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<WalletTransaction> page = walletTransactionRepository.findAllByPlatformWallet_IdOrderByCreatedAtDesc(
                platformWallet.getId(), pageable);

        Page<PlatformWalletTransactionResponse> mappedPage = page.map(this::mapTransaction);
        return PageResponse.of(pageNo, size, mappedPage);
    }

    private PlatformWallet getPlatformWallet() {
        return platformWalletRepository
                .findPlatformWallet()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PLATFORM_WALLET_NOT_FOUND));
    }

    private PlatformWalletTransactionResponse mapTransaction(WalletTransaction transaction) {
        return PlatformWalletTransactionResponse.builder()
                .transactionId(transaction.getId())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .status(
                        transaction.getStatus() != null
                                ? transaction.getStatus().getStatusName()
                                : null)
                .bookingId(
                        transaction.getBooking() != null
                                ? transaction.getBooking().getId()
                                : null)
                .build();
    }
}
