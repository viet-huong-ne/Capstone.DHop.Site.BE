package capstone.dhop.site.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "platform_wallet")
public class PlatformWallet extends AbstractBaseModel {

    @Version
    private Long version;

    @Column(name = "balance", precision = 15, scale = 2, nullable = false)
    private BigDecimal balance;

    @PrePersist
    public void prePersist() {
        if (balance == null) {
            balance = BigDecimal.ZERO;
        }
    }
}
