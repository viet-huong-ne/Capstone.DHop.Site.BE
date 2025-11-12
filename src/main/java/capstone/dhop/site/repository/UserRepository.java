package capstone.dhop.site.repository;

import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import org.jetbrains.annotations.NotNull;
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

    @Query(
            """
                    SELECT u FROM User u
                    LEFT JOIN FETCH u.wallet
                    LEFT JOIN FETCH u.roles r
                    LEFT JOIN FETCH r.permissions
                    LEFT JOIN FETCH u.dancer
                    LEFT JOIN FETCH u.choreography
                    WHERE u.userUUID = :uuid
                    """)
    Optional<User> findByUserUUID(String uuid);

    @Query(
            """
                    SELECT u FROM User u
                    LEFT JOIN FETCH u.wallet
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

    @NotNull
    @Override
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
    Optional<User> findById(@NotNull Long id);

    @EntityGraph(attributePaths = {"roles", "choreography", "dancer", "wallet"})
    @Query("SELECT u FROM User u WHERE LOWER(u.name) LIKE LOWER(:name)")
    List<User> findUsersByName(@Param("name") String name);

    @Modifying
    @Query("UPDATE User u SET u.name = :name, u.avatar = :avatar WHERE u.id = :id")
    void updateBasicInfo(Long id, String name, String avatar);

    boolean existsByEmail(String email);

    @Query(
            """
                    SELECT u FROM User u
                    LEFT JOIN FETCH u.roles
                    LEFT JOIN FETCH u.dancer d
                    LEFT JOIN FETCH d.status
                    LEFT JOIN FETCH u.choreography c
                    LEFT JOIN FETCH c.status
                    """)
    List<User> findAllUser();

    @EntityGraph(
            attributePaths = {
                    "roles",
                    "roles.permissions",
                    "wallet",
                    "choreography",
                    "choreography.areas",
                    "choreography.danceTypes",
                    "dancer",
                    "dancer.areas",
                    "dancer.danceTypes",
                    "choreography.profiles",
                    "userSubscriptions.subscription",
                    "userSubscriptions.subscription.permissions",
                    "userSubscriptions.status",
                    "status",
            })
    @Query("""
                SELECT u
                FROM User u
                JOIN u.roles r
                WHERE r.name = :roleEnum
            """)
    Page<User> findByRoleWithRelations(RoleEnum roleEnum, Pageable pageable);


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
}
