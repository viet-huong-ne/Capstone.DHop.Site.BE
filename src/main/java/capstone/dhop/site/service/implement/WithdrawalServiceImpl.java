package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.staff.ApprovalAction;
import capstone.dhop.site.dto.request.withdrawal.WithdrawalNoteRequest;
import capstone.dhop.site.dto.request.withdrawal.WithdrawalRequest;
import capstone.dhop.site.dto.response.withdrawal.WithdrawalResponse;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.WithdrawalMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.WithdrawalRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.WithdrawalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static capstone.dhop.site.mapper.NotificationMapper.withdrawalNotification;
import static capstone.dhop.site.model.enums.NotificationEventEnum.WITHDRAW_COMPLETED;
import static capstone.dhop.site.model.enums.NotificationEventEnum.WITHDRAW_FAILED;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Withdrawal Service")
@Transactional(rollbackFor = ApplicationException.class)
class WithdrawalServiceImpl implements WithdrawalService {

    private final AuthService authService;
    private final StatusHelperService statusHelperService;
    private final WithdrawalRepository withdrawalRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public ResponseData submitWithdrawalRequest(WithdrawalRequest request) {
        User user = authService.getCurrentUser();

        BigDecimal balance = user.getWallet().getBalance();

        if (request.getAmount().compareTo(BigDecimal.valueOf(300000)) < 0) {
            throw new ApplicationException(ErrorConstant.MIN_WITHDRAW_AMOUNT);
        }

        if (request.getAmount().compareTo(balance) > 0) {
            throw new ApplicationException(ErrorConstant.WITHDRAW_EXCEED_BALANCE);
        }

        Status withdrawalStatus = statusHelperService.get(StatusEnum.WITHDRAW_REQUEST);

        Withdrawal withdrawal = Withdrawal.builder()
                .user(user)
                .bankAccount(request.getBankAccount())
                .amount(request.getAmount())
                .description(request.getDescription())
                .status(withdrawalStatus)
                .build();

        withdrawalRepository.save(withdrawal);

        return ResponseData.builder()
                .code(200)
                .message("Successfully submitted withdrawal request")
                .build();
    }

    @Override
    public List<WithdrawalResponse> getAllPendingWithdrawals() {
        Status status = statusHelperService.get(StatusEnum.WITHDRAW_REQUEST);
        return withdrawalRepository.findAllByStatus(status).stream()
                .map(WithdrawalMapper::build)
                .toList();
    }

    @Override
    @Transactional
    public WithdrawalResponse approveWithdrawal(long id) {
        User processUser = authService.getCurrentUser();

        Status withdrawalStatus = statusHelperService.get(StatusEnum.WITHDRAW_SUCCESS);
        Status transactionStatus = statusHelperService.get(StatusEnum.TRANSACTION_PAID);

        Withdrawal withdrawal = withdrawalRepository
                .findWithdrawalById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.WITHDRAWAL_NOT_FOUND));

        User user = withdrawal.getUser();
        Wallet wallet = user.getWallet();
        BigDecimal currentBalance = wallet.getBalance();
        BigDecimal withdrawalAmount = withdrawal.getAmount();

        wallet.setBalance(currentBalance.subtract(withdrawalAmount));

        WalletTransaction walletTransaction = WalletTransaction.builder()
                .type(WalletTransactionType.WITHDRAW)
                .wallet(wallet)
                .amount(withdrawalAmount.negate())
                .description("Yêu cầu rút tiền đã được chấp thuận bởi: " + processUser.getName())
                .status(transactionStatus)
                .build();

        wallet.getTransactions().add(walletTransaction);

        withdrawal.setStatus(withdrawalStatus);
        withdrawal.setProcessedAt(Instant.now());
        withdrawal.setProcessedBy(processUser);
        withdrawal.setWalletTransaction(walletTransaction);

        String targetUser = withdrawal.getUser().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this, targetUser, WITHDRAW_COMPLETED, withdrawalNotification(ApprovalAction.approve, targetUser)));

        return WithdrawalMapper.build(withdrawal);
    }

    @Override
    @Transactional
    public WithdrawalResponse denyWithdrawal(long id, WithdrawalNoteRequest request) {
        User processUser = authService.getCurrentUser();

        Status status = statusHelperService.get(StatusEnum.WITHDRAW_FAIL);

        Withdrawal withdrawal = withdrawalRepository
                .findWithdrawalById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.WITHDRAWAL_NOT_FOUND));
        withdrawal.setProcessedAt(Instant.now());
        withdrawal.setProcessedBy(processUser);
        withdrawal.setNote(request.getNote());
        withdrawal.setStatus(status);

        withdrawalRepository.save(withdrawal);

        String targetUser = withdrawal.getUser().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this, targetUser, WITHDRAW_FAILED, withdrawalNotification(ApprovalAction.reject, targetUser)));

        return WithdrawalMapper.build(withdrawal);
    }

    @Override
    public List<WithdrawalResponse> getCurrentUserWithdrawal() {
        User user = authService.getCurrentUser();
        List<Withdrawal> withdrawals = withdrawalRepository.findAllByUser(user.getId());
        return withdrawals.stream()
                .map(WithdrawalMapper::build)
                .toList();
    }
}
