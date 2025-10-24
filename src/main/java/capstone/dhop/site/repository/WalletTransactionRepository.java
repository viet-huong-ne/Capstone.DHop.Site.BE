package capstone.dhop.site.repository;

import capstone.dhop.site.model.WalletTransaction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {

    @Query(
            """
                SELECT DISTINCT wt
                FROM WalletTransaction wt
                JOIN FETCH wt.status s
                JOIN FETCH wt.wallet w
                JOIN FETCH w.user u
                LEFT JOIN FETCH wt.booking b
                LEFT JOIN FETCH wt.payment
                WHERE u.userUUID = :uuid
                  AND s.statusName = :statusName
            """)
    List<WalletTransaction> findAllByUserUUIDAndStatus(
            @Param("uuid") String uuid, @Param("statusName") String statusName);
}
