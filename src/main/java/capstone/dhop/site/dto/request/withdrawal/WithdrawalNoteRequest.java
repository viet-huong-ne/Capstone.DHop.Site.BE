package capstone.dhop.site.dto.request.withdrawal;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class WithdrawalNoteRequest {
    @NotNull
    @ErrorKey(@ErrorKey.Mapping(constraint = NotNull.class, error = ErrorConstant.WITHDRAWAL_NOT_NOT_NULL))
    private String note;
}
