package capstone.dhop.site.repository;

import capstone.dhop.site.dto.response.user.UserWithProfileDTO;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import java.util.List;
import java.util.Optional;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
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
                    WHERE u.id = :id
                    """)
    Optional<User> findById(@NotNull Long id);

    List<User> findAllByNameLike(String name);

    @Query(
            """
                    SELECT new capstone.dhop.site.dto.response.user.UserWithProfileDTO
                    (
                        u.id, u.userUUID, u.name, u.email, u.active,
                        w.balance,
                        r.name,
                        d.about, d.price, d.teamSize,
                        c.about, c.price, c.yearExperience
                    )
                    FROM User u
                    LEFT JOIN u.wallet w
                    LEFT JOIN u.roles r
                    LEFT JOIN Dancer d ON d.user = u
                    LEFT JOIN Choreography c ON c.user = u
                    WHERE u.userUUID = :uuid
                    """)
    Optional<UserWithProfileDTO> findUserWithProfile(@Param("uuid") String uuid);

    @Query(
            """
                        SELECT DISTINCT u
                        FROM User u
                        LEFT JOIN FETCH u.roles r
                        LEFT JOIN FETCH u.choreography c
                        LEFT JOIN FETCH u.dancer
                        LEFT JOIN FETCH u.wallet
                        LEFT JOIN FETCH r.permissions
                        LEFT JOIN FETCH c.areas
                        LEFT JOIN FETCH c.danceTypes
                        WHERE r.name IN :role
                    """)
    Page<User> findAllChoreographerByRoles(RoleEnum role, Pageable pageable);

    @Query(
            """
                        SELECT DISTINCT u
                        FROM User u
                        LEFT JOIN FETCH u.roles r
                        LEFT JOIN FETCH u.choreography
                        LEFT JOIN FETCH u.dancer c
                        LEFT JOIN FETCH u.wallet
                        LEFT JOIN FETCH r.permissions
                        LEFT JOIN FETCH c.areas
                        LEFT JOIN FETCH c.danceTypes
                        WHERE r.name IN :role
                    """)
    Page<User> findAllDancerByRoles(RoleEnum role, Pageable pageable);

    boolean existsByEmail(String email);

    @Override
    @Query(
            """
                    SELECT u FROM User u
                    LEFT JOIN FETCH u.roles
                    LEFT JOIN FETCH u.dancer d
                    LEFT JOIN FETCH d.status
                    LEFT JOIN FETCH u.choreography c
                    LEFT JOIN FETCH c.status
                    """)
    List<User> findAll();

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
                "dancer.danceTypes"
            })
    @Query("SELECT u FROM User u WHERE u.id IN :ids")
    List<User> findAllWithRelationsByIdIn(@Param("ids") List<Long> ids);
}
