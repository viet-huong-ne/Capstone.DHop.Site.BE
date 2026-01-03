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

    @Query(
            """
            SELECT c FROM CrewDanceGroup c
            LEFT JOIN FETCH c.activationStatus
            LEFT JOIN FETCH c.workStatus
            LEFT JOIN FETCH c.status
            LEFT JOIN FETCH c.dancer
            WHERE c.id = :id
            """)
    Optional<CrewDanceGroup> findByCrewId(@Param("id") Long id);

    @Query(
            """
            SELECT c FROM CrewDanceGroup c
            LEFT JOIN FETCH c.activationStatus
            LEFT JOIN FETCH c.workStatus
            LEFT JOIN FETCH c.status
            WHERE c.dancer.id = :dancerId
            AND c.activationStatus.statusName = "DANCE_CREW_ACTIVATED"
            """)
    List<CrewDanceGroup> findByDancerIdAndBookingIsNull(@Param("dancerId") Long dancerId);

    @Query(
            """
            SELECT c FROM CrewDanceGroup c
            LEFT JOIN FETCH c.activationStatus
            LEFT JOIN FETCH c.workStatus
            LEFT JOIN FETCH c.status
            WHERE c.dancer.id = :dancerId
            """)
    List<CrewDanceGroup> findByDancerId(@Param("dancerId") Long dancerId);

    @Query(
            """
            SELECT c FROM CrewDanceGroup c
            LEFT JOIN FETCH c.activationStatus
            LEFT JOIN FETCH c.workStatus
            LEFT JOIN FETCH c.status
            WHERE c.dancer.id = :dancerId
            AND (:status IS NULL OR c.status.statusName = :status)
            """)
    Page<CrewDanceGroup> findByDancerIdAndStatus(
            @Param("dancerId") Long dancerId, @Param("status") String status, Pageable pageable);

    // ✅ NEW: Filter theo activation status
    @Query(
            """
            SELECT c FROM CrewDanceGroup c
            LEFT JOIN FETCH c.activationStatus
            LEFT JOIN FETCH c.workStatus
            WHERE c.dancer.id = :dancerId
            AND (:activationStatus IS NULL OR c.activationStatus.statusName = :activationStatus)
            """)
    Page<CrewDanceGroup> findByDancerIdAndActivationStatus(
            @Param("dancerId") Long dancerId,
            @Param("activationStatus") String activationStatus,
            Pageable pageable);

    // ✅ NEW: Filter theo work status
    @Query(
            """
            SELECT c FROM CrewDanceGroup c
            LEFT JOIN FETCH c.activationStatus
            LEFT JOIN FETCH c.workStatus
            WHERE c.dancer.id = :dancerId
            AND (:workStatus IS NULL OR c.workStatus.statusName = :workStatus)
            """)
    Page<CrewDanceGroup> findByDancerIdAndWorkStatus(
            @Param("dancerId") Long dancerId, @Param("workStatus") String workStatus, Pageable pageable);

    // ✅ NEW: Filter kết hợp cả 2 fields
    @Query(
            """
            SELECT c FROM CrewDanceGroup c
            LEFT JOIN FETCH c.activationStatus
            LEFT JOIN FETCH c.workStatus
            WHERE c.dancer.id = :dancerId
            AND (:activationStatus IS NULL OR c.activationStatus.statusName = :activationStatus)
            AND (:workStatus IS NULL OR c.workStatus.statusName = :workStatus)
            """)
    Page<CrewDanceGroup> findByDancerIdAndActivationStatusAndWorkStatus(
            @Param("dancerId") Long dancerId,
            @Param("activationStatus") String activationStatus,
            @Param("workStatus") String workStatus,
            Pageable pageable);

    @Modifying
    @Query("DELETE FROM CrewDanceGroup c WHERE c.id IN :ids")
    void deleteByIds(@Param("ids") List<Long> ids);
}
