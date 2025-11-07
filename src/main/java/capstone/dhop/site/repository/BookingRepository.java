package capstone.dhop.site.repository;

import capstone.dhop.site.model.Booking;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("SELECT b FROM Booking b WHERE b.choreography.user.id = :userId OR b.customer.id = :userId")
    List<Booking> findByUserId(Long userId);

    @NotNull
    @Override
    @Query(
            """
                            SELECT b FROM Booking b
                            LEFT JOIN FETCH b.status
                            LEFT JOIN FETCH b.choreography c
                            LEFT JOIN FETCH c.status
                            LEFT JOIN FETCH c.user
                            LEFT JOIN FETCH b.crewDanceGroups
                            LEFT JOIN FETCH b.area
                            LEFT JOIN FETCH b.bookingExtraServices be
                            LEFT JOIN FETCH be.extraService
                            LEFT JOIN FETCH b.trainingSessions ts
                            LEFT JOIN FETCH b.customer cu
                            LEFT JOIN FETCH cu.roles
                            LEFT JOIN FETCH ts.status
                            LEFT JOIN FETCH b.bookingComplain
                            WHERE b.id = :bookingId
                    """)
    Optional<Booking> findById(@NotNull Long bookingId);

    @NotNull
    @Override
    @Query(
            """
                            SELECT b FROM Booking b
                            LEFT JOIN FETCH b.status
                            LEFT JOIN FETCH b.choreography c
                            LEFT JOIN FETCH c.status
                            LEFT JOIN FETCH c.user
                            LEFT JOIN FETCH b.crewDanceGroups
                            LEFT JOIN FETCH b.area
                            LEFT JOIN FETCH b.bookingExtraServices be
                            LEFT JOIN FETCH be.extraService
                            LEFT JOIN FETCH b.trainingSessions ts
                            LEFT JOIN FETCH b.customer cu
                            LEFT JOIN FETCH cu.roles
                            LEFT JOIN FETCH ts.status
                            LEFT JOIN FETCH b.bookingComplain
                    """)
    List<Booking> findAll();
}
