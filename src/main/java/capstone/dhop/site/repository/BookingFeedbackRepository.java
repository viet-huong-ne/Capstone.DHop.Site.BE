package capstone.dhop.site.repository;

import capstone.dhop.site.model.BookingFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookingFeedbackRepository extends JpaRepository<BookingFeedback, Long> {
    @Override
    @Query("""
                SELECT b FROM BookingFeedback b
                LEFT JOIN FETCH b.toUser u
                LEFT JOIN FETCH b.fromUser fu
                LEFT JOIN FETCH b.status
            """)
    List<BookingFeedback> findAll();
}
