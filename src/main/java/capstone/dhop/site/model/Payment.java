package capstone.dhop.site.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "payment")
public class Payment extends AbstractBaseModel {
    @Column(name = "amount")
    private Integer amount;

    @Column(name = "order_code")
    private String orderCode;

    @OneToOne(mappedBy = "payment")
    private WalletTransaction walletTransaction;
}
