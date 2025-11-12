package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.wallet.WalletTransactionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.WalletMapper;
import capstone.dhop.site.model.WalletTransaction;
import capstone.dhop.site.repository.WalletTransactionRepository;
import capstone.dhop.site.service.interfaces.WalletTransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Wallet Transaction Service")
class WalletTransactionServiceImpl implements WalletTransactionService {

    private final WalletTransactionRepository walletTransactionRepository;

    @Override
    public List<WalletTransactionResponse> getWalletTransactionHistory() {
        List<WalletTransaction> list = walletTransactionRepository.findAllByUserUUIDAndStatus(
                SecurityContextHolder.getContext().getAuthentication().getName());
        if (list.isEmpty()) {
            return List.of();
        }
        return list.stream().map(WalletMapper::build).toList();
    }

    @Override
    public WalletTransactionResponse getWalletTransactionHistoryById(Long id) {
        return walletTransactionRepository
                .findByIdWithAllRelations(id)
                .map(WalletMapper::build)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.WALLET_TRANSACTION_NOT_FOUND));
    }
}
