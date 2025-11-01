package capstone.dhop.site.repository;

import capstone.dhop.site.model.Complain;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplainRepository extends JpaRepository<Complain, Long> {
    Optional<Complain> findTopByBooking_IdOrderByCreatedAtDesc(Long bookingId);

    Page<Complain> findAllByStatus_StatusName(String statusName, Pageable pageable);

    Page<Complain> findAll(Pageable pageable);
}
