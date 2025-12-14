package capstone.dhop.site.repository;

import capstone.dhop.site.model.BookingFeedback;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingFeedbackRepository extends JpaRepository<BookingFeedback, Long> {

    @Query(
            "SELECT bf.toUser.id, AVG(bf.rating) FROM BookingFeedback bf WHERE bf.toUser.id IN :ids GROUP BY bf.toUser.id")
    List<Object[]> findAverageRatingByUserIds(@Param("ids") List<Long> ids);

    @NotNull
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
    Optional<BookingFeedback> findByIdWithDetails(@NotNull Long id);

    @Query(
            """
                    SELECT COALESCE(AVG(bf.rating), 0.0)
                    FROM BookingFeedback bf
                    WHERE bf.toUser.id = :userId
                    AND bf.rating IS NOT NULL
                    """)
    Double calculateAverageRatingByUserId(Long userId);

    @Query(
            """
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
    List<BookingFeedback> findFeedbackOfChoreographer(@Param("userId") Long userId);

    @Query("""
                SELECT f FROM BookingFeedback f
                WHERE f.booking.id IN :bookingIds
                  AND f.toUser.id = :userId
            """)
    List<BookingFeedback> findFeedbackByBookingIds(
            @Param("userId") Long userId,
            @Param("bookingIds") List<Long> bookingIds
    );


    @Override
    @Query(
            """
                        SELECT f FROM BookingFeedback f
                        LEFT JOIN FETCH f.toUser tu
                        LEFT JOIN FETCH f.status
                        LEFT JOIN FETCH f.fromUser
                    """)
    List<BookingFeedback> findAll();
}
