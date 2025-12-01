package capstone.dhop.site.repository;

import capstone.dhop.site.model.PlatformWallet;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PlatformWalletRepository extends JpaRepository<PlatformWallet, Long> {
    
    /**
     * Get the single platform wallet (there should be only one)
     * @return Platform wallet
     */
    @Query("SELECT pw FROM PlatformWallet pw ORDER BY pw.id ASC LIMIT 1")
    Optional<PlatformWallet> findPlatformWallet();
}

