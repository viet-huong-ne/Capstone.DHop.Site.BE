package capstone.dhop.site.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import capstone.dhop.site.model.RefreshToken;
import capstone.dhop.site.model.User;
import jakarta.transaction.Transactional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenAndDeviceId(String token, String deviceId);

    long countByUser(User user);

    @Transactional
    @Modifying
    @Query(
            value = "DELETE FROM refresh_token WHERE id = ("
                    + "SELECT id FROM refresh_token WHERE user_id = :userId ORDER BY created_at LIMIT 1"
                    + ")",
            nativeQuery = true)
    void deleteOldestTokenOfUser(@Param("userId") Long userId);

    Optional<RefreshToken> findByDeviceIdAndUser(String deviceId, User user);
}
