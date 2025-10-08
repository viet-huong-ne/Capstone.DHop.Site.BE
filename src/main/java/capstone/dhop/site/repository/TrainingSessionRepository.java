package capstone.dhop.site.repository;

import capstone.dhop.site.model.TrainingSession;
import java.time.Instant;
import java.util.ArrayList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TrainingSessionRepository extends JpaRepository<TrainingSession, Long> {
    @Query(
            "SELECT ts FROM TrainingSession ts WHERE ts.choreography.user.id = :choreographyId AND ts.scheduledTime BETWEEN :startTime AND :endTime")
    ArrayList<TrainingSession> getChoreographyBookingSchedule(
            @Param("choreographyId") Long choreographyId,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime);
}
