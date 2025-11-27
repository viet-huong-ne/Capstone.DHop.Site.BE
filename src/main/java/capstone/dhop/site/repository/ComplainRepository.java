package capstone.dhop.site.repository;

import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.Complain;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ComplainRepository extends JpaRepository<Complain, Long> {
    Optional<Complain> findTopByBooking_IdOrderByCreatedAtDesc(Long bookingId);

    Page<Complain> findAllByStatus_StatusName(String statusName, Pageable pageable);

    Page<Complain> findAll(Pageable pageable);

    @Query(
            """
                    SELECT c FROM Complain c
                    LEFT JOIN c.booking
                    LEFT JOIN c.status
                    LEFT JOIN c.previousStatus
                    WHERE c.booking = :booking
                    """)
    Optional<Complain> findComplainByBooking(Booking booking);
}
