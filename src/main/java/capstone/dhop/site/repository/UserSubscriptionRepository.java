package capstone.dhop.site.repository;

import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.UserSubscription;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
    Set<UserSubscription> getByUserId(Long id);

    @Query("SELECT us FROM UserSubscription us WHERE us.status = :status AND us.toDate < :now")
    List<UserSubscription> findExpiredSubscriptions(@Param("status") Status status, @Param("now") Instant now);

    @Query("SELECT CASE WHEN COUNT(us) > 0 THEN true ELSE false END " + "FROM UserSubscription us "
            + "WHERE us.user = :user "
            + "AND us.subscription.name = :subscriptionName "
            + "AND us.status = :status")
    boolean existsByUserAndCodeAndStatus(
            @Param("user") User user,
            @Param("subscriptionName") String subscriptionName,
            @Param("status") Status status);

    @Query(
            """
            SELECT us
            FROM UserSubscription us
            LEFT JOIN FETCH us.subscription sub
            LEFT JOIN FETCH us.status s
            LEFT JOIN FETCH us.user
            WHERE sub.name = :subscriptionName AND s.statusName = :statusName
            """)
    List<UserSubscription> findBySubscriptionNameAndStatus(
            @Param("subscriptionName") String subscriptionName, @Param("statusName") String statusName);
}
