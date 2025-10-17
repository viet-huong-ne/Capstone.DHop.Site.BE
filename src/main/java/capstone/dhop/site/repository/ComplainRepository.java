package capstone.dhop.site.repository;

import capstone.dhop.site.model.Complain;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplainRepository extends JpaRepository<Complain, Long> {
    Optional<Complain> findTopByBooking_IdOrderByCreatedAtDesc(Long bookingId);
}
