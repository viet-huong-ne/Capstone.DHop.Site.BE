package capstone.dhop.site.model;

import capstone.dhop.site.model.enums.WalletTransactionType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "wallet")
public class Wallet extends AbstractBaseModel {

    @Column(name = "balance", precision = 15, scale = 2)
    private BigDecimal balance;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Builder.Default
    @OneToMany(
            mappedBy = "wallet",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<WalletTransaction> transactions = new HashSet<>();

    @PrePersist
    public void prePersist() {
        if (balance == null) {
            balance = BigDecimal.ZERO;
        }
    }

    public WalletTransaction createTransaction(
            Wallet wallet,
            Payment payment,
            BigDecimal amount,
            WalletTransactionType type,
            String description,
            Status status) {

        WalletTransaction transaction = WalletTransaction.builder()
                .wallet(wallet)
                .payment(payment)
                .amount(amount)
                .type(type)
                .description(description)
                .status(status)
                .build();

        wallet.getTransactions().add(transaction);

        return transaction;
    }

}
