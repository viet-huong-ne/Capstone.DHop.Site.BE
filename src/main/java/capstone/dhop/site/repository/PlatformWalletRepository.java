package capstone.dhop.site.repository;

import capstone.dhop.site.model.PlatformWallet;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import capstone.dhop.site.model.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PlatformWalletRepository extends JpaRepository<PlatformWallet, Long> {

    /**
     * Get the single platform wallet (there should be only one)
     * @return Platform wallet
     */
    @Query("SELECT pw FROM PlatformWallet pw ORDER BY pw.id ASC LIMIT 1")
    Optional<PlatformWallet> findPlatformWallet();
    @Query("""
    SELECT wt
    FROM WalletTransaction wt
    WHERE wt.platformWallet IS NOT NULL
      AND wt.createdAt BETWEEN :start AND :end
""")
    List<WalletTransaction> findPlatformTransactionsBetween(
            @Param("start") Instant start,
            @Param("end") Instant end
    );

}
