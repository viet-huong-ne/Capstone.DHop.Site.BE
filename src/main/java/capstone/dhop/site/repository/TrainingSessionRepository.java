package capstone.dhop.site.repository;

import capstone.dhop.site.model.TrainingSession;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TrainingSessionRepository extends JpaRepository<TrainingSession, Long> {
    @Query("SELECT ts FROM TrainingSession ts " + " LEFT JOIN FETCH ts.status "
            + " LEFT JOIN FETCH ts.choreography c "
            + " LEFT JOIN FETCH c.status "
            + " LEFT JOIN FETCH c.user "
            + " LEFT JOIN FETCH ts.booking b"
            + " LEFT JOIN FETCH b.status "
            + " LEFT JOIN FETCH b.area "
            + " LEFT JOIN FETCH b.customer "
            + " LEFT JOIN FETCH b.bookingExtraServices bes "
            + " LEFT JOIN FETCH bes.extraService "
            + " LEFT JOIN FETCH b.bookingFeedbacks bf "
            + " LEFT JOIN FETCH bf.fromUser "
            + " LEFT JOIN FETCH bf.toUser "
            + " LEFT JOIN FETCH bf.status "
            + " WHERE ts.choreography.user.id = :userId "
            + " AND FUNCTION('DATE', ts.scheduledTime) BETWEEN :startTime AND :endTime")
    List<TrainingSession> getChoreographyBookingSchedule(
            @Param("userId") Long userId, @Param("startTime") LocalDate startTime, @Param("endTime") LocalDate endTime);

    @Query(
            """
            SELECT ts FROM TrainingSession ts
            LEFT JOIN FETCH ts.booking
            LEFT JOIN FETCH ts.status
            WHERE ts.id = :id
            """)
    Optional<TrainingSession> findTrainingSessionById(Long id);

    @Query("SELECT ts FROM TrainingSession ts "
            + "LEFT JOIN FETCH ts.booking b "
            + "LEFT JOIN FETCH b.status bs "
            + "WHERE ts.choreography.user.id = :choreographerId "
            + "AND ts.status.statusName NOT IN ('TRAINING_SESSION_ABSENT', 'TRAINING_SESSION_SUSSECCFUL', 'TRAINING_SESSION_CANCELLED') "
            + "AND (b.status IS NULL OR b.status.statusName != 'BOOKING_CANCELLED')")
    List<TrainingSession> findActiveSessionsByChoreographer(@Param("choreographerId") Long choreographerId);

    @Query(
            """
    SELECT ts FROM TrainingSession ts
    JOIN ts.booking b
    JOIN b.status s
    WHERE b.choreography.id = :choreographerId
""")
    List<TrainingSession> getAllByChoreographerId(@Param("choreographerId") Long choreographyId);

    @Query(
            """
    SELECT ts
    FROM TrainingSession ts
    JOIN ts.booking b
    WHERE b.choreography.user.id = :choreographerId
      AND DATE(ts.scheduledTime) = :date
""")
    List<TrainingSession> findByChoreographerIdAndDate(
            @Param("choreographerId") Long choreographerId, @Param("date") LocalDate date);
}
