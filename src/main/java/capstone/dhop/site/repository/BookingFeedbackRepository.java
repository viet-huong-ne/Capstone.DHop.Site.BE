package capstone.dhop.site.repository;

import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;
import capstone.dhop.site.model.BookingFeedback;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
    @NotNull
    @Override
    @Query(
            """
            SELECT bf FROM BookingFeedback bf
                LEFT JOIN FETCH bf.toUser
                LEFT JOIN FETCH bf.fromUser
                LEFT JOIN FETCH bf.status
                LEFT JOIN FETCH bf.booking b
                LEFT JOIN FETCH b.customer
                    WHERE bf.id = :id
            """)
    Optional<BookingFeedback> findById(@NotNull Long id);

    @Query("""
            SELECT COALESCE(AVG(bf.rating), 0.0)
            FROM BookingFeedback bf
            WHERE bf.toUser.id = :userId
            AND bf.rating IS NOT NULL
            """)
    Double calculateAverageRatingByUserId(Long userId);

    @Query("""
            SELECT bf FROM BookingFeedback bf
            LEFT JOIN FETCH bf.fromUser
            LEFT JOIN FETCH bf.toUser
            LEFT JOIN FETCH bf.booking
            WHERE bf.toUser.id = :userId
            ORDER BY bf.createdAt DESC
            """)
    Page<BookingFeedback> findByToUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    @Query("""
        SELECT f FROM BookingFeedback f
        WHERE f.toUser.id = :userId

    """)
    List<BookingFeedback> findFeedbackOfChoreographer(
            @Param("userId") Long userId
    );
}
