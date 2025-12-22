package capstone.dhop.site.repository;

import capstone.dhop.site.model.Performance;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PerformanceRepository extends JpaRepository<Performance, Long> {
    @Query(
            """
            SELECT p FROM Performance p
            LEFT JOIN FETCH p.status
            LEFT JOIN FETCH p.dancer
            LEFT JOIN FETCH p.choreographer
            LEFT JOIN FETCH p.booking
            LEFT JOIN FETCH p.videos
            LEFT JOIN FETCH p.images
            WHERE p.id = :id
            """)
    Optional<Performance> findByPerformanceId(Long id);

    @Query(
            """
            SELECT p FROM Performance p
            LEFT JOIN FETCH p.status s
            LEFT JOIN FETCH p.dancer
            LEFT JOIN FETCH p.choreographer c
            LEFT JOIN FETCH p.booking
            LEFT JOIN FETCH p.videos
            LEFT JOIN FETCH p.images
            WHERE c.id = :id AND s.statusName = :statusName
            """)
    List<Performance> findByChoreographerId(long id, String statusName);

    @Query(
            """
            SELECT p FROM Performance p
            LEFT JOIN FETCH p.status s
            LEFT JOIN FETCH p.choreographer
            LEFT JOIN FETCH p.dancer c
            LEFT JOIN FETCH p.booking
            LEFT JOIN FETCH p.videos
            LEFT JOIN FETCH p.images
            WHERE c.id = :id AND s.statusName = :statusName
            """)
    List<Performance> findByDancerId(long id, String statusName);

    @Query(
            """
            SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
            FROM Performance p
            WHERE p.id = :performanceId
            AND p.choreographer.id = :choreographerId
            """)
    boolean belongToChoreographer(long performanceId, long choreographerId);

    @Query(
            """
            SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
            FROM Performance p
            WHERE p.id = :performanceId AND p.dancer.id = :userDancerId
            """)
    boolean belongsToDancer(long performanceId, long userDancerId);

    @Query(
            """
            SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
            FROM Performance p
            WHERE p.id = :performanceId AND p.choreographer.id = :userChoreographerId
            """)
    boolean belongsToChoreographer(long performanceId, long userChoreographerId);

    @Query(
            """
            SELECT p FROM Performance p
            LEFT JOIN FETCH p.status s
            LEFT JOIN FETCH p.dancer d
            LEFT JOIN FETCH d.user du
            LEFT JOIN FETCH p.choreographer c
            LEFT JOIN FETCH c.user cu
            LEFT JOIN FETCH p.booking
            LEFT JOIN FETCH p.videos
            LEFT JOIN FETCH p.images
            WHERE s.statusName = :statusName
            ORDER BY p.createdAt DESC
            """)
    List<Performance> findAllByStatusName(String statusName);
}
