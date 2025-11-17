package capstone.dhop.site.repository;

import capstone.dhop.site.model.WalletTransaction;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {

    @EntityGraph(attributePaths = {"status", "wallet", "wallet.user", "booking", "payment"})
    Page<WalletTransaction> findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(
            @Param("uuid") String uuid, Pageable pageable);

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
