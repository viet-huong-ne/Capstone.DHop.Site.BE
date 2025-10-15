package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.withdrawal.WithDrawlRequestDTO;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.WithdrawalRequest;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.WithdrawalRequestRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Withdrawal Service")
@Transactional(rollbackFor = ApplicationException.class)
class WithdrawalServiceImpl {

    private final AuthService authService;
    private final StatusHelperService statusHelperService;
    private final WithdrawalRequestRepository withdrawalRequestRepository;

    ResponseData submitWithdrawalRequest(WithDrawlRequestDTO request) {
        User user = authService.getCurrentUser();

        Status status = statusHelperService.get(StatusEnum.WALLET_STATUS_WITHDRAW_REQUEST);

        WithdrawalRequest withdrawalRequest = WithdrawalRequest.builder()
                .user(user)
                .bankAccount(request.getBankAccount())
                .amount(request.getAmount())
                .description(request.getDescription())
                .status(status)
                .build();

        withdrawalRequestRepository.save(withdrawalRequest);

        return ResponseData.builder()
                .code(200)
                .message("Successfully submitted withdrawal request")
                .build();
    }

}
