package capstone.dhop.site.repository;

import capstone.dhop.site.model.Complain;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ComplainRepository extends JpaRepository<Complain, Long> {
    Optional<Complain> findTopByBooking_IdOrderByCreatedAtDesc(Long bookingId);
}
