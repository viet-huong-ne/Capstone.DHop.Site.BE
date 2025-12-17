package capstone.dhop.site.repository;

import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.Withdrawal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface WithdrawalRepository extends JpaRepository<Withdrawal, Long> {

    @Query(
            """
            SELECT w FROM Withdrawal w
            LEFT JOIN FETCH w.user
            LEFT JOIN FETCH w.status
            LEFT JOIN FETCH w.walletTransaction
            WHERE w.status = :status""")
    List<Withdrawal> findAllByStatus(Status status);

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
    Optional<Withdrawal> findWithdrawalById(Long id);

    @Query(
            """
            SELECT w FROM Withdrawal w
            LEFT JOIN FETCH w.user u
            LEFT JOIN FETCH w.status
            LEFT JOIN FETCH w.walletTransaction
            WHERE u = :user
            """)
    List<Withdrawal> findAllByUser(User user);
}
