package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.response.wallet.WalletTransactionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.WalletMapper;
import capstone.dhop.site.repository.WalletTransactionRepository;
import capstone.dhop.site.service.interfaces.WalletTransactionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import capstone.dhop.site.dto.PageResponse;



@Service
@RequiredArgsConstructor
@Slf4j(topic = "Wallet Transaction Service")
class WalletTransactionServiceImpl implements WalletTransactionService {

    private final WalletTransactionRepository walletTransactionRepository;

    @Override
    public PageResponse<List<WalletTransactionResponse>> getWalletTransactionHistory(int pageNo, int pageSize) {
        int safePageNo = Math.max(1, pageNo);
        int safePageSize = Math.max(1, pageSize);
        Pageable pageable = PageRequest.of(
                safePageNo - 1, safePageSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<WalletTransactionResponse> page = walletTransactionRepository
                .findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(
                        SecurityContextHolder.getContext().getAuthentication().getName(), pageable)
                .map(WalletMapper::build);

        return PageResponse.of(safePageNo, safePageSize, page);
    }

    @Override
    public WalletTransactionResponse getWalletTransactionHistoryById(Long id) {
        return walletTransactionRepository
                .findByIdWithAllRelations(id)
                .map(WalletMapper::build)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.WALLET_TRANSACTION_NOT_FOUND));
    }
}
