package capstone.dhop.site.dto.response.withdrawal;

import capstone.dhop.site.model.Withdrawal;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Builder
public class WithdrawalResponse {

    private Long withdrawalId;

    private String avatar;

    private String name;

    private String email;

    private BigDecimal amount;

    private String description;

    private String status;

    private String processedBy;

    private Instant processedAt;

    private String note;

    private String bankAccount;

    public static WithdrawalResponse of(Withdrawal request) {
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
                .processedAt(request.getProcessedAt() == null ? null : request.getProcessedAt())
                .bankAccount(request.getBankAccount())
                .build();
    }
}
