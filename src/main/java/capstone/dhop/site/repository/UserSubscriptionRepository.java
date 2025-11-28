package capstone.dhop.site.repository;

import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.UserSubscription;
import capstone.dhop.site.model.enums.RoleEnum;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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

    @Query(
            value =
                    """
                    SELECT DISTINCT us
                    FROM UserSubscription us
                    JOIN FETCH us.subscription sub
                    JOIN FETCH us.status s
                    JOIN FETCH us.user u
                    LEFT JOIN FETCH u.dancer d
                    LEFT JOIN FETCH u.choreography ch
                    WHERE sub.name IN :subscriptionNames
                      AND s.statusName = :statusName
                      AND (
                            :role IS NULL
                            OR (:role = capstone.dhop.site.model.enums.RoleEnum.DANCER AND d IS NOT NULL)
                            OR (:role = capstone.dhop.site.model.enums.RoleEnum.CHOREOGRAPHY AND ch IS NOT NULL)
                      )
                    """,
            countQuery =
                    """
                    SELECT COUNT(DISTINCT us)
                    FROM UserSubscription us
                    JOIN us.subscription sub
                    JOIN us.status s
                    JOIN us.user u
                    LEFT JOIN u.dancer d
                    LEFT JOIN u.choreography ch
                    WHERE sub.name IN :subscriptionNames
                      AND s.statusName = :statusName
                      AND (
                            :role IS NULL
                            OR (:role = capstone.dhop.site.model.enums.RoleEnum.DANCER AND d IS NOT NULL)
                            OR (:role = capstone.dhop.site.model.enums.RoleEnum.CHOREOGRAPHY AND ch IS NOT NULL)
                      )
                    """)
    Page<UserSubscription> findActiveSubscriptionsByNamesAndRole(
            @Param("subscriptionNames") List<String> subscriptionNames,
            @Param("statusName") String statusName,
            @Param("role") RoleEnum role,
            Pageable pageable);
}
