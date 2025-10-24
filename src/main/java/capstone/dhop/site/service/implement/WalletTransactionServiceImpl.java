package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.wallet.WalletTransactionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.WalletTransaction;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.WalletTransactionRepository;
import capstone.dhop.site.service.interfaces.WalletTransactionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Wallet Transaction Service")
class WalletTransactionServiceImpl implements WalletTransactionService {

    private final WalletTransactionRepository walletTransactionRepository;

    @Override
    public List<WalletTransactionResponse> getWalletTransactionHistory() {
        List<WalletTransaction> list = walletTransactionRepository.findAllByUserUUIDAndStatus(
                SecurityContextHolder.getContext().getAuthentication().getName(), StatusEnum.PAYMENT_PAID.name());
        return list.stream().map(WalletTransactionResponse::from).toList();
    }

    @Override
    public WalletTransactionResponse getWalletTransactionHistoryById(Long id) {
        return WalletTransactionResponse.from(walletTransactionRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.WALLET_TRANSACTION_NOT_FOUND)));
    }
}
