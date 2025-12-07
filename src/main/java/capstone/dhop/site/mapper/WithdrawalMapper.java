package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.withdrawal.WithdrawalResponse;
import capstone.dhop.site.model.Withdrawal;
import capstone.dhop.site.util.DateTimeUtils;
import org.springframework.stereotype.Component;

@Component
public class WithdrawalMapper {
    public static WithdrawalResponse build(Withdrawal request) {
        return WithdrawalResponse.builder()
                .withdrawalId(request.getId())
                .avatar(request.getUser().getAvatar())
                .name(request.getUser().getName())
                .email(request.getUser().getEmail())
                .amount(request.getAmount())
                .description(request.getDescription())
                .note(request.getNote())
                .status(request.getStatus().getStatusName())
                .processedBy(
                        request.getProcessedBy() == null
                                ? ""
                                : request.getProcessedBy().getName())
                .processedAt(DateTimeUtils.format(request.getProcessedAt()))
                .bankAccount(request.getBankAccount())
                .build();
    }
}
