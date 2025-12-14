package capstone.dhop.site.dto.request.withdrawal;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawalRequest implements Serializable {

    @DecimalMin(value = "300000")
    @ErrorKey(@ErrorKey.Mapping(constraint = DecimalMin.class, error = ErrorConstant.WITHDRAWAL_REQUEST_MIN_VALUE))
    private BigDecimal amount;

    @NotBlank
    @ErrorKey(@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.BANK_ACCOUNT_REQUIRED))
    private String bankAccount;

    private String description;
}
