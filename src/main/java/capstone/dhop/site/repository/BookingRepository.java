package capstone.dhop.site.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import capstone.dhop.site.model.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {
}
