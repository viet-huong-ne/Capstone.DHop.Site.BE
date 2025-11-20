package capstone.dhop.site.repository;

import capstone.dhop.site.model.User;
import capstone.dhop.site.model.UserSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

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

    @Query(
            """
                    SELECT us
                    FROM UserSubscription us
                    LEFT JOIN FETCH us.user u
                    LEFT JOIN FETCH us.subscription sub
                    LEFT JOIN FETCH sub.permissions
                    LEFT JOIN FETCH us.status s
                    LEFT JOIN FETCH us.user
                    WHERE u.id = :id AND s.statusName = 'USER_SUBSCRIPTION_ACTIVE'
                    """)
    Optional<UserSubscription> getByUserId(Long id);
}
