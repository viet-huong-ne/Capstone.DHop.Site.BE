package capstone.dhop.site.repository;

import capstone.dhop.site.model.User;
import capstone.dhop.site.model.UserSubscription;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, Long> {
    @Query(
            """
            SELECT us
            FROM UserSubscription us
            LEFT JOIN FETCH us.subscription
            LEFT JOIN FETCH us.status s
            LEFT JOIN FETCH us.user
            WHERE us.user = :user AND s.statusName = :statusName
            """)
    List<UserSubscription> findByUserAndStatusName(User user, String statusName);
}
