package capstone.dhop.site.repository;

import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.DancerProfile;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface DancerRepository extends JpaRepository<Dancer, Long> {
    @Query(""" 
            SELECT d FROM Dancer d 
                LEFT JOIN FETCH d.user u
                LEFT JOIN FETCH d.performances perf
                LEFT JOIN FETCH perf.videos
                LEFT JOIN FETCH perf.images
                LEFT JOIN FETCH d.status
                LEFT JOIN FETCH d.extraServices
                LEFT JOIN FETCH d.profiles p
                LEFT JOIN FETCH p.experiences
                LEFT JOIN FETCH p.videos
                LEFT JOIN FETCH p.images
                LEFT JOIN FETCH p.achievements
            WHERE d.user.id = :id""")
    Optional<Dancer> findByUserId(Long id);

    @Query("""
            SELECT DISTINCT c FROM Dancer c
            LEFT JOIN FETCH c.user u
            LEFT JOIN FETCH u.wallet
            LEFT JOIN FETCH u.dancer
            LEFT JOIN FETCH c.areas
            LEFT JOIN FETCH c.danceTypes dt
            LEFT JOIN FETCH dt.status
            LEFT JOIN FETCH c.performances p
            LEFT JOIN FETCH p.videos
            LEFT JOIN FETCH p.status
            LEFT JOIN FETCH p.images
            LEFT JOIN FETCH c.status
            LEFT JOIN FETCH c.profiles pr
            LEFT JOIN FETCH pr.videos
            LEFT JOIN FETCH pr.experiences
            LEFT JOIN FETCH pr.images
            LEFT JOIN FETCH pr.achievements
            WHERE c.status.statusName = :statusName
            """)
    Page<Dancer> findAllPendingApprovalDancers(String statusName, Pageable pageable);

    @Query(
            """
                    SELECT d FROM Dancer d
                    LEFT JOIN FETCH d.user u
                    LEFT JOIN FETCH d.performances perf
                    LEFT JOIN FETCH perf.videos
                    LEFT JOIN FETCH perf.images
                    LEFT JOIN FETCH d.status
                    LEFT JOIN FETCH d.extraServices
                    LEFT JOIN FETCH d.profiles p
                    LEFT JOIN FETCH p.experiences
                    LEFT JOIN FETCH p.videos
                    LEFT JOIN FETCH p.images
                    LEFT JOIN FETCH p.achievements
                    LEFT JOIN FETCH d.areas
                    LEFT JOIN FETCH d.danceTypes
                    LEFT JOIN FETCH d.crewDanceGroups cd
                    LEFT JOIN FETCH cd.status
                    WHERE d.id = :id
                    """)
    Optional<Dancer> findDancerDetailById(@NotNull Long id);

    @Query(
            """
                    SELECT d FROM Dancer d
                    LEFT JOIN FETCH d.user u
                    LEFT JOIN FETCH d.performances p
                    LEFT JOIN FETCH p.videos
                    LEFT JOIN FETCH p.status
                    LEFT JOIN FETCH d.status
                    LEFT JOIN FETCH d.extraServices
                    LEFT JOIN FETCH d.profiles
                    LEFT JOIN FETCH d.areas
                    LEFT JOIN FETCH d.danceTypes
                    LEFT JOIN FETCH d.crewDanceGroups cd
                    LEFT JOIN FETCH cd.status
                    WHERE d.user = :user
                    """)
    Optional<Dancer> findByUser(User user);

    @Query(
            """
                    SELECT d FROM Dancer d
                    LEFT JOIN FETCH d.user
                    LEFT JOIN FETCH d.crewDanceGroups cd
                    LEFT JOIN FETCH cd.status
                    WHERE d.user.userUUID = :userUUID
                    """)
    Optional<Dancer> findByUserUUID(String userUUID);

    Long countByCreatedAtBetween(Instant start, Instant end);

    @EntityGraph(
            attributePaths = {
                "user",
                "status",
                "profiles",
                "profiles.experiences",
                "profiles.videos",
                "profiles.images",
                "profiles.achievements",
                "areas",
                "danceTypes",
                "performances",
                "performances.videos",
                "performances.images"
            })
    @Query("SELECT d FROM Dancer d WHERE d.id = :id")
    Optional<Dancer> findByDancerId(Long id);

    @Modifying
    @Query(
            """
                        UPDATE Dancer d
                        SET d.danceCrewName = :danceGroupName,
                            d.teamSize = :teamSize,
                            d.price = :price,
                            d.yearExperience = :yearExperience,
                            d.bankAccount = :bankAccount
                        WHERE d.id = :id
                    """)
    void updateBasicInfo(
            Long id,
            String danceGroupName,
            BigDecimal price,
            Integer teamSize,
            String bankAccount,
            Integer yearExperience);

    @Modifying
    @Query(value = "DELETE FROM dancer_dance_type WHERE dancer_id = :dancerId", nativeQuery = true)
    void deleteDanceTypes(Long dancerId);

    @Modifying
    @Query(
            value =
                    """
                            INSERT INTO dancer_dance_type (dancer_id, dance_type_id)
                            SELECT :dancer_id, dt.id FROM dance_type dt WHERE dt.id IN :danceTypeIds
                            """,
            nativeQuery = true)
    void insertDanceTypes(Long dancer_id, Set<Long> danceTypeIds);

    @Modifying
    @Query(value = "DELETE FROM dancers_work_area_list WHERE dancer_id = :dancer_id", nativeQuery = true)
    void deleteAreas(Long dancer_id);

    @Modifying
    @Query(
            value =
                    """
                            INSERT INTO dancers_work_area_list (dancer_id, area_id)
                            SELECT :dancer_id, a.id FROM area a WHERE a.id IN :areaIds
                            """,
            nativeQuery = true)
    void insertAreas(Long dancer_id, Set<Long> areaIds);

    @Query(
            """
                    SELECT ch FROM Dancer ch
                    LEFT JOIN FETCH ch.user u
                    LEFT JOIN FETCH u.userSubscriptions us
                    LEFT JOIN FETCH us.subscription
                    LEFT JOIN FETCH u.wallet
                    LEFT JOIN FETCH ch.profiles p
                    LEFT JOIN FETCH p.experiences
                    LEFT JOIN FETCH p.videos
                    LEFT JOIN FETCH p.images
                    LEFT JOIN FETCH p.achievements
                    LEFT JOIN FETCH ch.areas
                    LEFT JOIN FETCH ch.danceTypes
                    WHERE u.id = :userId
                    """)
    Optional<Dancer> findDancerByUserId(Long userId);

    @Query(
            """
                    SELECT DISTINCT d FROM Dancer d
                    LEFT JOIN FETCH d.user
                    LEFT JOIN FETCH d.areas
                    LEFT JOIN FETCH d.danceTypes
                    LEFT JOIN FETCH d.status
                    LEFT JOIN FETCH d.extraServices
                    LEFT JOIN FETCH d.crewDanceGroups cd
                    LEFT JOIN FETCH cd.status
                    WHERE d.user.id IN :userIds
                    """)
    List<Dancer> findByUserIdsWithBasicInfo(@Param("userIds") List<Long> userIds);

    @Query(
            """
                    SELECT DISTINCT p FROM DancerProfile p
                    LEFT JOIN FETCH p.dancer d
                    LEFT JOIN FETCH p.experiences e
                    LEFT JOIN FETCH p.videos
                    LEFT JOIN FETCH p.images
                    LEFT JOIN FETCH p.achievements
                    WHERE d.user.id IN :userIds
                    ORDER BY e.experienceIndex
                    """)
    List<DancerProfile> fetchFullProfilesByUserIds(@Param("userIds") List<Long> userIds);

    @Query(
            """
                    SELECT c FROM Dancer c
                    LEFT JOIN FETCH c.danceTypes
                    LEFT JOIN FETCH c.areas
                    WHERE c.vectorSynced IS NULL or c.vectorSynced = FALSE
                    """)
    List<Dancer> findAllDancerNotSynced();

    @Query(
            """
            SELECT DISTINCT d FROM Dancer d
            LEFT JOIN FETCH d.user u
            LEFT JOIN FETCH d.performances perf
            LEFT JOIN FETCH perf.videos
            LEFT JOIN FETCH perf.images
            LEFT JOIN FETCH d.status
            LEFT JOIN FETCH d.extraServices
            LEFT JOIN FETCH d.profiles p
            LEFT JOIN FETCH p.experiences
            LEFT JOIN FETCH p.videos
            LEFT JOIN FETCH p.images
            LEFT JOIN FETCH p.achievements
            LEFT JOIN FETCH d.areas
            LEFT JOIN FETCH d.danceTypes
            LEFT JOIN FETCH d.crewDanceGroups cd
            LEFT JOIN FETCH cd.status
            WHERE d.id IN :ids
            """)
    List<Dancer> findAllDancerById(@NotNull Set<Long> ids);
}
