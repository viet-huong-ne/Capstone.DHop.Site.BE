package capstone.dhop.site.dto.request.withdrawal;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.DecimalMin;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class WithdrawalRequest implements Serializable {

    @DecimalMin(value = "300000")
    @ErrorKey(@ErrorKey.Mapping(constraint = DecimalMin.class, error = ErrorConstant.WITHDRAWAL_REQUEST_MIN_VALUE))
    private BigDecimal amount;

    private String bankAccount;

    private String description;
}
