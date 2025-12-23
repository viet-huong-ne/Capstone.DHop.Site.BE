package capstone.dhop.site.repository;

import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    @Query(
            """
                    SELECT u FROM User u
                    LEFT JOIN FETCH u.wallet
                    LEFT JOIN FETCH u.roles r
                    LEFT JOIN FETCH r.permissions
                    LEFT JOIN FETCH u.dancer
                    LEFT JOIN FETCH u.choreography
                    LEFT JOIN FETCH u.userSubscriptions us
                    LEFT JOIN FETCH us.subscription s
                    LEFT JOIN FETCH s.permissions sp
                    WHERE u.email = :email
                    """)
    Optional<User> findByEmail(String email);

    @EntityGraph(
            attributePaths = {
                "wallet",
                "roles",
                "roles.permissions",
                "userSubscriptions",
                "userSubscriptions.status",
                "userSubscriptions.subscription",
                "userSubscriptions.subscription.permissions"
            })
    @Query("SELECT u FROM User u WHERE u.userUUID = :uuid")
    Optional<User> findByUserUUID(String uuid);

    @Query(
            """
                    SELECT u FROM User u
                    LEFT JOIN FETCH u.wallet
                    LEFT JOIN FETCH u.roles r
                    LEFT JOIN FETCH r.permissions
                    LEFT JOIN FETCH u.dancer
                    LEFT JOIN FETCH u.choreography
                    LEFT JOIN FETCH u.status
                    LEFT JOIN FETCH u.roles
                    WHERE u.id = :id
                    """)
    Optional<User> findUserById(Long id);

    @EntityGraph(attributePaths = {"roles", "choreography", "dancer", "wallet", "status"})
    @Query(
            """
        SELECT u FROM User u
        LEFT JOIN FETCH u.status s
        WHERE LOWER(u.name) LIKE LOWER(:name)
        AND (s.statusName IS NULL OR s.statusName != 'USER_BANNED')
        """)
    List<User> findUsersByName(@Param("name") String name);

    @Modifying
    @Query("UPDATE User u SET u.name = :name, u.avatar = :avatar, u.phone = :phone WHERE u.id = :id")
    void updateBasicInfo(Long id, String name, String avatar, String phone);

    boolean existsByEmail(String email);

    @Query(
            """
                    SELECT u FROM User u
                    LEFT JOIN FETCH u.roles
                    LEFT JOIN FETCH u.status
                    LEFT JOIN FETCH u.wallet w
                    LEFT JOIN FETCH u.dancer d
                    LEFT JOIN FETCH u.choreography c
                    WHERE u.id IN :userIds
                    """)
    List<User> findBasicUsersByIds(@Param("userIds") List<Long> userIds);

    @Query(
            """
                    SELECT u FROM User u
                    LEFT JOIN FETCH u.status
                    LEFT JOIN FETCH u.roles
                    LEFT JOIN FETCH u.dancer
                    LEFT JOIN FETCH u.choreography
                    LEFT JOIN FETCH u.wallet
                    LEFT JOIN FETCH u.userSubscriptions
                    """)
    List<User> findAllUsers();

    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = :roleEnum")
    long countByRoles(RoleEnum roleEnum);

    @Query(
            """
            SELECT u.id
            FROM User u
            JOIN u.roles r
            LEFT JOIN u.status us
            LEFT JOIN u.userSubscriptions usub ON usub.status.statusName = :activeStatus
            LEFT JOIN usub.subscription sub
            LEFT JOIN sub.permissions sp
            LEFT JOIN u.dancer d
            LEFT JOIN d.areas da
            LEFT JOIN d.status ds
            LEFT JOIN d.danceTypes dt
            LEFT JOIN u.choreography c
            LEFT JOIN c.danceTypes ct
            LEFT JOIN c.status cs
            LEFT JOIN c.areas ca
            LEFT JOIN u.wallet
            WHERE r.name = :roleEnum
                AND (:name IS NULL OR :name = '' OR LOWER(u.name) LIKE LOWER(CONCAT('%', :name, '%')))
                AND (
                    :areas IS NULL OR (
                        (:roleEnum = 'DANCER' AND da.id IN :areas)
                            OR
                        (:roleEnum = 'CHOREOGRAPHY' AND ca.id IN :areas)
                        )
                    )
                AND (
                    :danceTypes IS NULL OR (
                        (:roleEnum = 'DANCER' AND dt.id IN :danceTypes)
                            OR
                        (:roleEnum = 'CHOREOGRAPHY' AND ct.id IN :danceTypes)
                        )
                    )
                AND (
                    (:roleEnum = 'DANCER' AND ds.statusName = :dancerStatus)
                        OR
                    (:roleEnum = 'CHOREOGRAPHY' AND cs.statusName = :choreographerStatus)
                )
                AND u.active = true
                AND (us.statusName IS NULL OR us.statusName != 'USER_BANNED')
                GROUP BY u.id
                ORDER BY
                        MAX(CASE WHEN sp.permission IN :vipPermissions THEN 2
                                    WHEN sp.permission IN :basePermissions THEN 1 ELSE 0 END) DESC,
                        MAX(CASE WHEN sp.permission IN :allBoostPermissions THEN usub.createdAt ELSE NULL END) DESC NULLS LAST
            """)
    Page<Long> findUserIdsByRoleWithPriority(
            @Param("roleEnum") RoleEnum roleEnum,
            @Param("activeStatus") String activeStatus,
            @Param("vipPermissions") List<String> vipPermissions,
            @Param("basePermissions") List<String> basePermissions,
            @Param("allBoostPermissions") List<String> allBoostPermissions,
            @Param("choreographerStatus") String choreographerStatus,
            @Param("dancerStatus") String dancerStatus,
            @Param("name") String name,
            @Param("areas") List<Long> areas,
            @Param("danceTypes") List<Long> danceTypes,
            Pageable pageable);

    @Query("""
            SELECT Count(u) FROM User u WHERE u.createdAt >= :monthAgo
            """)
    Long countByCreatedAtAfter(Instant monthAgo);

    Long countByCreatedAtBetween(Instant start, Instant end);

    @Query("""
            SELECT u FROM User u WHERE u.createdAt >= :monthAgo
            """)
    List<User> findByCreatedAtAfter(Instant monthAgo);

    Long countByActiveTrue();

    @Query("""
            SELECT u FROM User u WHERE u.token =  :fcmToken
            """)
    Optional<User> findByFCMToken(String fcmToken);
}
