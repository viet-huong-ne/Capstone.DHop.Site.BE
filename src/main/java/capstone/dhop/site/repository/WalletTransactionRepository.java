package capstone.dhop.site.repository;

import capstone.dhop.site.model.WalletTransaction;
import capstone.dhop.site.model.enums.WalletTransactionType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @Query(
            """
        SELECT DISTINCT wt
        FROM WalletTransaction wt
        JOIN FETCH wt.status s
        JOIN FETCH wt.wallet w
        JOIN FETCH w.user u
        LEFT JOIN FETCH wt.booking b
        LEFT JOIN FETCH b.status
        LEFT JOIN FETCH wt.payment p
        WHERE wt.wallet.id = :walletId
        AND wt.type = :type
    """)
    List<WalletTransaction> findByWalletIdAndType(
            @Param("walletId") Long walletId, @Param("type") WalletTransactionType type);

    @EntityGraph(attributePaths = {"status", "booking"})
    Page<WalletTransaction> findAllByPlatformWallet_IdOrderByCreatedAtDesc(
            Long platformWalletId, Pageable pageable);
}
