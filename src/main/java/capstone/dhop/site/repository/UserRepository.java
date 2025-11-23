package capstone.dhop.site.repository;

import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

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


    @EntityGraph(attributePaths = {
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
                    LEFT JOIN FETCH u.userSubscriptions
                    LEFT JOIN FETCH u.area
                    LEFT JOIN FETCH u.roles r
                    LEFT JOIN FETCH r.permissions
                    LEFT JOIN FETCH u.dancer d
                    LEFT JOIN FETCH d.status ds
                    LEFT JOIN FETCH d.danceTypes
                    LEFT JOIN FETCH d.extraServices
                    LEFT JOIN FETCH d.crewDanceGroups
                    LEFT JOIN FETCH d.areas
                    LEFT JOIN FETCH u.choreography c
                    LEFT JOIN FETCH c.areas
                    LEFT JOIN FETCH c.danceTypes
                    LEFT JOIN FETCH c.extraServices
                    LEFT JOIN FETCH c.status cs
                    LEFT JOIN FETCH c.profiles p
                    LEFT JOIN FETCH p.achievements
                    LEFT JOIN FETCH p.experiences
                    LEFT JOIN FETCH p.images
                    LEFT JOIN FETCH p.videos
                    WHERE u.userUUID = :userUUID
                    """)
    Optional<User> findUserWithAllDetails(String userUUID);

    @Query(
            """
                    SELECT u FROM User u
                    LEFT JOIN FETCH u.wallet
                    LEFT JOIN FETCH u.roles r
                    LEFT JOIN FETCH r.permissions
                    LEFT JOIN FETCH u.dancer
                    LEFT JOIN FETCH u.choreography
                    LEFT JOIN FETCH u.status
                    LEFT JOIN FETCH u.area
                    LEFT JOIN FETCH u.roles
                    WHERE u.id = :id
                    """)
    Optional<User> findUserById(Long id);

    @EntityGraph(attributePaths = {"roles", "choreography", "dancer", "wallet"})
    @Query("SELECT u FROM User u WHERE LOWER(u.name) LIKE LOWER(:name)")
    List<User> findUsersByName(@Param("name") String name);

    @Modifying
    @Query("UPDATE User u SET u.name = :name, u.avatar = :avatar, u.phone = :phone WHERE u.id = :id")
    void updateBasicInfo(Long id, String name, String avatar, String phone);

    boolean existsByEmail(String email);

    // 2. Lấy full entity theo list ID với EntityGraph
    @EntityGraph(
            attributePaths = {
                    "roles",
                    "wallet",
                    "choreography",
                    "choreography.areas",
                    "choreography.danceTypes",
                    "dancer",
                    "dancer.areas",
                    "dancer.danceTypes",
                    "userSubscriptions.subscription",
                    "userSubscriptions.subscription.permissions",
                    "userSubscriptions.status",
                    "status"
            })
    @Query("SELECT u FROM User u WHERE u.id IN :ids")
    List<User> findAllByIdsWithRelations(@Param("ids") List<Long> ids);

    @Query(
            """
                    SELECT u FROM User u
                    LEFT JOIN FETCH u.status
                    LEFT JOIN FETCH u.roles
                    LEFT JOIN FETCH u.dancer
                    LEFT JOIN FETCH u.choreography
                    LEFT JOIN FETCH u.area
                    LEFT JOIN FETCH u.wallet
                    LEFT JOIN FETCH u.userSubscriptions
                    """)
    List<User> findAllUsers();

    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = :roleEnum")
    long countByRoles(RoleEnum roleEnum);

    @Query("""
            SELECT u.id
            FROM User u
            JOIN u.roles r
            LEFT JOIN u.userSubscriptions us ON us.status.statusName = :activeStatus
            LEFT JOIN us.subscription sub
            LEFT JOIN sub.permissions sp
            LEFT JOIN u.dancer d
            LEFT JOIN d.areas da
            LEFT JOIN u.choreography c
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
            GROUP BY u.id
            ORDER BY
                MAX(CASE WHEN sp.permission IN :vipPermissions THEN 2
                            WHEN sp.permission IN :basePermissions THEN 1 ELSE 0 END) DESC,
                MAX(CASE WHEN sp.permission IN :allBoostPermissions THEN us.createdAt ELSE NULL END) DESC NULLS LAST
            """)
    Page<Long> findUserIdsByRoleWithPriority(
            @Param("roleEnum") RoleEnum roleEnum,
            @Param("activeStatus") String activeStatus,
            @Param("vipPermissions") List<String> vipPermissions,
            @Param("basePermissions") List<String> basePermissions,
            @Param("allBoostPermissions") List<String> allBoostPermissions,
            @Param("name") String name,
            @Param("areas") List<Long> areas,
            Pageable pageable
    );
}
