package capstone.dhop.site.dto.request.withdrawal;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Builder
public class WithDrawlRequestDTO implements Serializable {

    private BigDecimal amount;

    private String bankAccount;

    private String description;

}
