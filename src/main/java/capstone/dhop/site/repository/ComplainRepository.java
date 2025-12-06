package capstone.dhop.site.repository;

import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.Complain;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ComplainRepository extends JpaRepository<Complain, Long> {
    Optional<Complain> findTopByBooking_IdOrderByCreatedAtDesc(Long bookingId);

    Optional<Complain> findTopByUserSubscription_IdOrderByCreatedAtDesc(Long userSubscriptionId);

    Page<Complain> findAllByStatus_StatusName(String statusName, Pageable pageable);

    Page<Complain> findAll(Pageable pageable);

    @Query(
            """
                    SELECT c FROM Complain c
                    LEFT JOIN c.booking
                    LEFT JOIN c.status
                    LEFT JOIN c.previousStatus
                    WHERE c.booking = :booking
                    """)
    Optional<Complain> findComplainByBooking(Booking booking);

    // Find all complains by booking ID
    @Query("SELECT c FROM Complain c WHERE c.booking.id = :bookingId")
    List<Complain> findByBooking_Id(@Param("bookingId") Long bookingId);

    // Count completed/denied complains by user for a booking
    @Query(
            """
                    SELECT COUNT(c) FROM Complain c
                    WHERE c.booking.id = :bookingId
                    AND c.fromUser.id = :userId
                    AND c.status.statusName IN :statusNames
                    """)
    long countByBooking_IdAndFromUser_IdAndStatus_StatusNameIn(
            @Param("bookingId") Long bookingId,
            @Param("userId") Long userId,
            @Param("statusNames") List<String> statusNames);

    // Find pending complain by user for a booking
    @Query(
            """
                    SELECT c FROM Complain c
                    WHERE c.booking.id = :bookingId
                    AND c.fromUser.id = :userId
                    AND c.status.statusName IN :statusNames
                    ORDER BY c.createdAt DESC
                    """)
    Optional<Complain> findFirstByBooking_IdAndFromUser_IdAndStatus_StatusNameIn(
            @Param("bookingId") Long bookingId,
            @Param("userId") Long userId,
            @Param("statusNames") List<String> statusNames);

    // Find pending complain by user for a subscription
    @Query(
            """
                    SELECT c FROM Complain c
                    WHERE c.userSubscription.id = :userSubscriptionId
                    AND c.fromUser.id = :userId
                    AND c.status.statusName IN :statusNames
                    ORDER BY c.createdAt DESC
                    """)
    Optional<Complain> findFirstByUserSubscription_IdAndFromUser_IdAndStatus_StatusNameIn(
            @Param("userSubscriptionId") Long userSubscriptionId,
            @Param("userId") Long userId,
            @Param("statusNames") List<String> statusNames);

    // Find pending general complain by user (no booking, no subscription)
    @Query(
            """
                    SELECT c FROM Complain c
                    WHERE c.booking IS NULL
                    AND c.userSubscription IS NULL
                    AND c.fromUser.id = :userId
                    AND c.status.statusName IN :statusNames
                    ORDER BY c.createdAt DESC
                    """)
    Optional<Complain> findFirstGeneralComplainByUserAndStatusIn(
            @Param("userId") Long userId, @Param("statusNames") List<String> statusNames);
}
