package capstone.dhop.site.repository;

import capstone.dhop.site.model.BookingFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

public interface BookingFeedbackRepository extends JpaRepository<BookingFeedback, Long> {
}
