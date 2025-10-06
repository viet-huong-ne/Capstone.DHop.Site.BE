package capstone.dhop.site.repository;

import capstone.dhop.site.model.TrainingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.ArrayList;

public interface TrainingSessionRepository extends JpaRepository<TrainingSession, Long> {
    @Query("SELECT ts FROM TrainingSession ts WHERE ts.choreography.user.id = :userId " +
            "AND FUNCTION('DATE', ts.scheduledTime) BETWEEN :startTime AND :endTime")
    ArrayList<TrainingSession>getChoreographyBookingSchedule(@Param("userId") Long userId, @Param("startTime") LocalDate startTime, @Param("endTime")  LocalDate  endTime);
}

