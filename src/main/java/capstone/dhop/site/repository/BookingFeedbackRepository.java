package capstone.dhop.site.repository;

import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;
import capstone.dhop.site.model.BookingFeedback;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BookingFeedbackRepository extends JpaRepository<BookingFeedback, Long> {
    @Query(
            """
            SELECT new capstone.dhop.site.dto.response.booking.BookingFeedbackResponse(
            fb.id,
            fb.comment,
            fb.rating,
            fb.fromUser.name,
            fb.status.statusName,
            fb.toUser.name,
            fb.createdAt)
            FROM BookingFeedback fb
            WHERE fb.booking.id = :bookingId
            """)
    List<BookingFeedbackResponse> findAllByBooking(Long bookingId);
}
