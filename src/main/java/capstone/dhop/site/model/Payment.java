package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(
        name = "payment",
        indexes = {
            @Index(name = "idx_payment_order_code", columnList = "order_code"),
            @Index(name = "idx_payment_user_id", columnList = "user_id"),
            @Index(name = "idx_payment_status_id", columnList = "status_id")
        })
public class Payment extends AbstractBaseModel {
    @Column(name = "amount")
    private Integer amount;

    @Column(name = "order_code")
    private String orderCode;

    @OneToOne(mappedBy = "payment")
    private WalletTransaction walletTransaction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id")
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
