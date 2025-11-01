package capstone.dhop.site.repository;

import capstone.dhop.site.model.WalletTransaction;
import java.util.List;
import java.util.Optional;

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
            """)
    List<WalletTransaction> findAllByUserUUIDAndStatus(
            @Param("uuid") String uuid);


    @Query(
            """
                        SELECT DISTINCT wt
                        FROM WalletTransaction wt
                        JOIN FETCH wt.status s
                        JOIN FETCH wt.wallet w
                        JOIN FETCH w.user u
                        LEFT JOIN FETCH wt.booking b
                        LEFT JOIN FETCH wt.payment
                        WHERE wt.id = :id
                    """)
    Optional<WalletTransaction> findByIdWithAllRelations(@Param("id") Long id);
}
