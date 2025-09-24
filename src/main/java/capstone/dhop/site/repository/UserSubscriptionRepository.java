package capstone.dhop.site.repository;

import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.UserSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, Long> {
    @Query("SELECT CASE WHEN COUNT(us) > 0 THEN TRUE ELSE FALSE END " +
            "FROM UserSubscription us " +
            "WHERE us.user.id = :userId " +
            "AND (:fromDate BETWEEN us.fromDate AND us.toDate OR :toDate BETWEEN us.fromDate AND us.toDate)")
    boolean existsByUserIdAndOverlapping(Long userId, Instant fromDate, Instant toDate);


    // Kiểm tra đã có subscription đang hoạt động chưa
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END " +
            "FROM UserSubscription p " +
            "WHERE p.user.id = :userId AND p.status.statusName = :statusCode")
    boolean existsByUserIdAndStatus_Code(Long userId, String statusCode);
    @Query("""
    SELECT us.subscription
    FROM UserSubscription us
    JOIN us.status st
    WHERE us.user.id = :userId AND st.statusName = :statusCode
""")
    Optional<Subscription> findActiveSubscriptionByUserId(Long userId, String statusCode);
}
