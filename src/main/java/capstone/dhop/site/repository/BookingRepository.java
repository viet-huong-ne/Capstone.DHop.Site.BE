package capstone.dhop.site.repository;

import capstone.dhop.site.model.Booking;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("SELECT b FROM Booking b WHERE b.choreography.user.id = :userId")
    List<Booking> findByUserId(Long userId);

    @NotNull
    @Override
    @Query("""
                    SELECT b FROM Booking b \s 
                    LEFT JOIN FETCH b.status
                    WHERE b.id = :bookingId
            """)
    Optional<Booking> findById(Long bookingId);
}
