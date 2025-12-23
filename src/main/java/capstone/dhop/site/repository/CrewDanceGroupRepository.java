package capstone.dhop.site.repository;

import capstone.dhop.site.model.CrewDanceGroup;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CrewDanceGroupRepository extends JpaRepository<CrewDanceGroup, Long> {

    @Query("SELECT d FROM CrewDanceGroup d WHERE d.id = :id")
    Optional<CrewDanceGroup> findByCrewId(Long id);

    @Query(
            """
            SELECT c FROM CrewDanceGroup c
            LEFT JOIN FETCH c.status
            WHERE c.dancer.id = :dancerId
            AND c.status.statusName = "DANCE_CREW_ACTIVE"
            """)
    List<CrewDanceGroup> findByDancerIdAndBookingIsNull(@Param("dancerId") Long dancerId);

    @Query(
            """
            SELECT c FROM CrewDanceGroup c
            LEFT JOIN FETCH c.status
            WHERE c.dancer.id = :dancerId
            """)
    List<CrewDanceGroup> findByDancerId(@Param("dancerId") Long dancerId);

    @Query(
            """
            SELECT c FROM CrewDanceGroup c
            LEFT JOIN FETCH c.status
            WHERE c.dancer.id = :dancerId
            AND (:status IS NULL OR c.status.statusName = :status)
            """)
    Page<CrewDanceGroup> findByDancerIdAndStatus(
            @Param("dancerId") Long dancerId, @Param("status") String status, Pageable pageable);

    @Modifying
    @Query("DELETE FROM CrewDanceGroup c WHERE c.id IN :ids")
    void deleteByIds(@Param("ids") List<Long> ids);
}
