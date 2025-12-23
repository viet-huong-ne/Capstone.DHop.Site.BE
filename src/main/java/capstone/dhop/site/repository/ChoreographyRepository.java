package capstone.dhop.site.repository;

import capstone.dhop.site.model.ChoreographerProfile;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.User;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChoreographyRepository extends JpaRepository<Choreography, Long> {
    @Query(
            """
                    SELECT ch FROM Choreography ch
                    LEFT JOIN FETCH ch.user u
                    LEFT JOIN FETCH ch.performances perf
                    LEFT JOIN FETCH perf.videos
                    LEFT JOIN FETCH perf.images
                    WHERE ch.user.id = :id
                    """)
    Optional<Choreography> findByUserId(Long id);

    @Query(
            """
                    SELECT DISTINCT c FROM Choreography c
                    LEFT JOIN FETCH c.user
                    LEFT JOIN FETCH c.areas
                    LEFT JOIN FETCH c.danceTypes
                    WHERE c.user.id IN :userIds
                    """)
    List<Choreography> findByUserIdsWithBasicInfo(@Param("userIds") List<Long> userIds);

    @Query(
            """
                    SELECT DISTINCT p FROM ChoreographerProfile p
                    LEFT JOIN FETCH p.choreography c
                    LEFT JOIN FETCH p.experiences e
                    LEFT JOIN FETCH p.videos
                    LEFT JOIN FETCH p.images
                    LEFT JOIN FETCH p.achievements
                    WHERE c.user.id IN :userIds
                    ORDER BY e.experienceIndex
                    """)
    List<ChoreographerProfile> fetchFullProfilesByUserIds(@Param("userIds") List<Long> userIds);

    @Query("SELECT ch FROM Choreography ch LEFT JOIN ch.user u LEFT JOIN ch.profiles WHERE ch.user = :user")
    Optional<Choreography> findChoreographyByUser(User user);

    @Query(
            """
            SELECT ch FROM Choreography ch
            LEFT JOIN FETCH ch.user u
            LEFT JOIN FETCH ch.profiles p
            LEFT JOIN FETCH p.experiences
            LEFT JOIN FETCH p.videos
            LEFT JOIN FETCH p.images
            LEFT JOIN FETCH p.achievements
            LEFT JOIN FETCH ch.areas
            LEFT JOIN FETCH ch.danceTypes
            LEFT JOIN FETCH ch.performances perf
            LEFT JOIN FETCH perf.videos
            LEFT JOIN FETCH perf.images
            WHERE ch.id = :id
            """)
    Optional<Choreography> findByChoreographerId(Long id);

    @Query(
            """
            SELECT DISTINCT ch FROM Choreography ch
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
    Optional<Choreography> findByUserIdWithProfiles(@Param("userId") Long userId);

    @Query("SELECT ch FROM Choreography ch LEFT JOIN ch.user u WHERE u.userUUID = :userUUID")
    Optional<Choreography> findByUserUUID(String userUUID);

    Long countByCreatedAtBetween(Instant start, Instant end);

    @Modifying
    @Query(
            """
                        UPDATE Choreography ch
                        SET ch.nickName = :nickName,
                            ch.price = :price,
                            ch.yearExperience = :yearExperience,
                            ch.bankAccount = :bankAccount
                        WHERE ch.id = :id
                    """)
    void updateBasicInfo(Long id, String nickName, BigDecimal price, Integer yearExperience, String bankAccount);

    @Modifying
    @Query(value = "DELETE FROM choreographer_dance_type WHERE choreography_id = :choreographyId", nativeQuery = true)
    void deleteDanceTypes(Long choreographyId);

    @Modifying
    @Query(
            value =
                    """
                            INSERT INTO choreographer_dance_type (choreography_id, dance_type_id)
                            SELECT :choreographyId, dt.id FROM dance_type dt WHERE dt.id IN :danceTypeIds
                            """,
            nativeQuery = true)
    void insertDanceTypes(Long choreographyId, Set<Long> danceTypeIds);

    @Modifying
    @Query(value = "DELETE FROM area_choreographer_list WHERE choreographer_id = :choreographyId", nativeQuery = true)
    void deleteAreas(Long choreographyId);

    @Modifying
    @Query(
            value =
                    """
                            INSERT INTO area_choreographer_list (choreographer_id, area_id)
                            SELECT :choreographyId, a.id FROM area a WHERE a.id IN :areaIds
                            """,
            nativeQuery = true)
    void insertAreas(Long choreographyId, Set<Long> areaIds);

    @Query(
            """
                    SELECT DISTINCT c FROM Choreography c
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
    Page<Choreography> findAllPendingChoreographer(String statusName, Pageable pageable);

    @Query(
            """
                SELECT DISTINCT c FROM Choreography c
                LEFT JOIN FETCH c.user u
                LEFT JOIN FETCH u.userSubscriptions us
                LEFT JOIN FETCH us.subscription
                LEFT JOIN FETCH u.wallet
                LEFT JOIN FETCH u.dancer
                LEFT JOIN FETCH c.areas
                LEFT JOIN FETCH c.danceTypes
                LEFT JOIN FETCH c.performances p
                LEFT JOIN FETCH p.videos
                LEFT JOIN FETCH p.status
                LEFT JOIN FETCH p.images
                LEFT JOIN FETCH c.status
                LEFT JOIN FETCH c.profiles pr
                LEFT JOIN FETCH c.extraServices
                WHERE c.id = :id
            """)
    Optional<Choreography> findDetailById(Long id);

    @Query(
            """
                    SELECT c FROM Choreography c
                    LEFT JOIN FETCH c.danceTypes
                    LEFT JOIN FETCH c.areas
                    WHERE c.vectorSynced IS NULL or c.vectorSynced = FALSE
                    """)
    List<Choreography> findAllChoreographerNotSynced();

    @Query(
            """
            SELECT DISTINCT c FROM Choreography c
            LEFT JOIN FETCH c.user u
            LEFT JOIN FETCH u.wallet
            LEFT JOIN FETCH u.dancer
            LEFT JOIN FETCH c.areas
            LEFT JOIN FETCH c.danceTypes
            LEFT JOIN FETCH c.performances p
            LEFT JOIN FETCH p.videos
            LEFT JOIN FETCH p.status
            LEFT JOIN FETCH p.images
            LEFT JOIN FETCH c.status
            WHERE c.id IN :ids
            """)
    List<Choreography> findAllChoreographerByIds(Set<Long> ids);
}
