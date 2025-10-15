package capstone.dhop.site.repository;

import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.Withdrawal;
import java.util.List;
import java.util.Optional;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface WithdrawalRepository extends JpaRepository<Withdrawal, Long> {

    @Query(
            """
            SELECT w FROM Withdrawal w\s
            LEFT JOIN FETCH w.user\s
            LEFT JOIN FETCH w.status\s
            LEFT JOIN FETCH w.walletTransaction\s
            WHERE w.status = :status
           \s""")
    List<Withdrawal> findAllByStatus(Status status);

    @Override
    @NotNull
    @Query(
            """
            SELECT DISTINCT w
            FROM Withdrawal w
            LEFT JOIN FETCH w.user u
            LEFT JOIN FETCH u.wallet wa
            LEFT JOIN FETCH w.status
            LEFT JOIN FETCH w.walletTransaction
            WHERE w.id = :id
            """)
    Optional<Withdrawal> findById(@NotNull Long id);
}
