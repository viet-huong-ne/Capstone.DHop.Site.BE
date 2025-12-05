package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.withdrawal.WithdrawalNoteRequest;
import capstone.dhop.site.dto.request.withdrawal.WithdrawalRequest;
import capstone.dhop.site.dto.response.withdrawal.WithdrawalResponse;

import java.util.List;

public interface WithdrawalService {

    ResponseData submitWithdrawalRequest(WithdrawalRequest request);

    List<WithdrawalResponse> getAllPendingWithdrawals();

    WithdrawalResponse approveWithdrawal(long id);

    WithdrawalResponse denyWithdrawal(long id, WithdrawalNoteRequest request);

    List<WithdrawalResponse> getCurrentUserWithdrawal();
}
