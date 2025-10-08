package capstone.dhop.site.repository;

import capstone.dhop.site.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {}
