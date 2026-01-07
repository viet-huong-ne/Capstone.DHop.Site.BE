package capstone.dhop.site.repository;

import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.BookingCrewAssignment;
import capstone.dhop.site.model.BookingExtraService;
import capstone.dhop.site.model.BookingFeedback;
import capstone.dhop.site.model.TrainingSession;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query(
            """
            SELECT DISTINCT b FROM Booking b
            LEFT JOIN FETCH b.status
            JOIN FETCH b.choreography c
            LEFT JOIN FETCH c.status
            LEFT JOIN FETCH c.user
            LEFT JOIN FETCH b.dancer d
            LEFT JOIN FETCH d.status
            LEFT JOIN FETCH d.user
            LEFT JOIN FETCH b.crewAssignments cd
            LEFT JOIN FETCH cd.crew cr
            LEFT JOIN FETCH cr.status
            LEFT JOIN FETCH cd.status
            LEFT JOIN FETCH b.area
            LEFT JOIN FETCH b.bookingExtraServices be
            LEFT JOIN FETCH be.extraService
            LEFT JOIN FETCH b.trainingSessions ts
            LEFT JOIN FETCH ts.status
            LEFT JOIN FETCH b.customer cu
            LEFT JOIN FETCH cu.roles
            LEFT JOIN FETCH b.bookingFeedbacks bf
            LEFT JOIN FETCH bf.toUser
            LEFT JOIN FETCH bf.fromUser
            LEFT JOIN FETCH bf.status
            LEFT JOIN FETCH b.goal
            LEFT JOIN FETCH b.danceTypes
            LEFT JOIN FETCH b.studentLevel
            WHERE (c.user.id = :userId OR cu.id = :userId)
            ORDER BY b.createdAt DESC
            """)
    List<Booking> findByUserId(Long userId);

    // Optimized query with status filter in database
    @Query(
            """
            SELECT DISTINCT b FROM Booking b
            LEFT JOIN FETCH b.status
            LEFT JOIN FETCH b.choreography c
            LEFT JOIN FETCH c.status
            LEFT JOIN FETCH c.user
            LEFT JOIN FETCH b.dancer d
            LEFT JOIN FETCH d.status
            LEFT JOIN FETCH d.user
            LEFT JOIN FETCH b.crewAssignments cd
            LEFT JOIN FETCH cd.crew cr
            LEFT JOIN FETCH cr.status
            LEFT JOIN FETCH cd.status
            LEFT JOIN FETCH b.area
            LEFT JOIN FETCH b.bookingExtraServices be
            LEFT JOIN FETCH be.extraService
            LEFT JOIN FETCH b.trainingSessions ts
            LEFT JOIN FETCH ts.status
            LEFT JOIN FETCH b.customer cu
            LEFT JOIN FETCH cu.roles
            LEFT JOIN FETCH b.bookingFeedbacks bf
            LEFT JOIN FETCH bf.toUser
            LEFT JOIN FETCH bf.fromUser
            LEFT JOIN FETCH bf.status
            LEFT JOIN FETCH b.goal
            LEFT JOIN FETCH b.danceTypes
            LEFT JOIN FETCH b.studentLevel
            WHERE (c.user.id = :userId OR cu.id = :userId)
            AND (:status IS NULL OR b.status.statusName = :status)
            ORDER BY b.createdAt DESC
            """)
    List<Booking> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);

    @Query(
            """
            SELECT DISTINCT b FROM Booking b
            LEFT JOIN FETCH b.status
            LEFT JOIN FETCH b.dancer d
            LEFT JOIN FETCH d.user du
            LEFT JOIN FETCH d.status
            LEFT JOIN FETCH b.crewAssignments cd
            LEFT JOIN FETCH cd.crew cr
            LEFT JOIN FETCH cr.status
            LEFT JOIN FETCH cd.status
            LEFT JOIN FETCH b.area
            LEFT JOIN FETCH b.bookingExtraServices be
            LEFT JOIN FETCH be.extraService
            LEFT JOIN FETCH b.customer cu
            LEFT JOIN FETCH cu.roles
            LEFT JOIN FETCH b.bookingFeedbacks bf
            LEFT JOIN FETCH bf.toUser
            LEFT JOIN FETCH bf.fromUser
            LEFT JOIN FETCH bf.status
            LEFT JOIN FETCH b.goal
            LEFT JOIN FETCH b.danceTypes
            WHERE du.id = :userId
            ORDER BY b.createdAt DESC
            """)
    List<Booking> findByDancerUserId(@Param("userId") Long userId);

    // Optimized query with status filter in database for dancer bookings
    @Query(
            """
            SELECT DISTINCT b FROM Booking b
            LEFT JOIN FETCH b.status
            LEFT JOIN FETCH b.dancer d
            LEFT JOIN FETCH d.user du
            LEFT JOIN FETCH d.status
            LEFT JOIN FETCH b.crewAssignments cd
            LEFT JOIN FETCH cd.crew cr
            LEFT JOIN FETCH cr.status
            LEFT JOIN FETCH cd.status
            LEFT JOIN FETCH b.area
            LEFT JOIN FETCH b.bookingExtraServices be
            LEFT JOIN FETCH be.extraService
            LEFT JOIN FETCH b.customer cu
            LEFT JOIN FETCH cu.roles
            LEFT JOIN FETCH b.bookingFeedbacks bf
            LEFT JOIN FETCH bf.toUser
            LEFT JOIN FETCH bf.fromUser
            LEFT JOIN FETCH bf.status
            LEFT JOIN FETCH b.goal
            LEFT JOIN FETCH b.danceTypes
            WHERE du.id = :userId
            AND (:status IS NULL OR b.status.statusName = :status)
            ORDER BY b.createdAt DESC
            """)
    List<Booking> findByDancerUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);

    @Query(
            """
                    SELECT DISTINCT b FROM Booking b
                    LEFT JOIN FETCH b.status
                    LEFT JOIN FETCH b.choreography c
                    LEFT JOIN FETCH c.status
                    LEFT JOIN FETCH c.user
                    LEFT JOIN FETCH b.dancer d
                    LEFT JOIN FETCH d.status
                    LEFT JOIN FETCH d.user
                    LEFT JOIN FETCH b.crewAssignments cd
                    LEFT JOIN FETCH cd.crew cr
                    LEFT JOIN FETCH cr.status
                    LEFT JOIN FETCH cd.status
                    LEFT JOIN FETCH b.area
                    LEFT JOIN FETCH b.bookingExtraServices be
                    LEFT JOIN FETCH be.extraService
                    LEFT JOIN FETCH b.trainingSessions ts
                    LEFT JOIN FETCH ts.status
                    LEFT JOIN FETCH b.customer cu
                    LEFT JOIN FETCH cu.roles
                    LEFT JOIN FETCH cu.wallet cuw
                    LEFT JOIN FETCH cuw.transactions
                    LEFT JOIN FETCH b.bookingComplain
                    LEFT JOIN FETCH b.bookingFeedbacks bf
                    LEFT JOIN FETCH bf.toUser
                    LEFT JOIN FETCH bf.fromUser
                    LEFT JOIN FETCH bf.status
                    LEFT JOIN FETCH b.jobPost
                    LEFT JOIN FETCH b.bookingTransactions
                    LEFT JOIN FETCH b.goal
                    LEFT JOIN FETCH b.danceTypes
                    LEFT JOIN FETCH b.studentLevel
                    LEFT JOIN FETCH b.actItems ai
                    LEFT JOIN FETCH ai.danceType
                    LEFT JOIN FETCH d.areas
                    LEFT JOIN FETCH d.danceTypes
                    WHERE b.id = :bookingId
                    """)
    Optional<Booking> findBookingById(Long bookingId);

    /**
     * Query tối giản cho admin getAllBooking - không load collections để tránh Cartesian product
     * Collections sẽ được load riêng bằng batch queries
     */
    @Query(
            """
                    SELECT DISTINCT b FROM Booking b
                    LEFT JOIN FETCH b.status
                    LEFT JOIN FETCH b.choreography c
                    LEFT JOIN FETCH c.status
                    LEFT JOIN FETCH c.user
                    LEFT JOIN FETCH b.dancer d
                    LEFT JOIN FETCH d.status
                    LEFT JOIN FETCH d.user
                    LEFT JOIN FETCH b.area
                    LEFT JOIN FETCH b.customer cu
                    LEFT JOIN FETCH cu.roles
                    LEFT JOIN FETCH cu.wallet
                    LEFT JOIN FETCH b.danceTypes
                    LEFT JOIN FETCH b.bookingComplain
                    LEFT JOIN FETCH b.goal
                    LEFT JOIN FETCH b.studentLevel
                    ORDER BY b.createdAt DESC
                    """)
    List<Booking> findAllBookingsWithDetails();

    @Query(
            "SELECT b FROM Booking b LEFT JOIN FETCH b.status LEFT JOIN FETCH b.trainingSessions WHERE b.status.statusName = 'BOOKING_PENDING' AND b.bookingDate <= :expiredTime")
    List<Booking> findAllPendingBefore(Instant expiredTime);

    @Query("SELECT b FROM Booking b "
            + "WHERE b.dancer.id = :dancerId "
            + "AND b.status.statusName NOT IN ('BOOKING_CANCELLED') "
            + "AND b.startTime IS NOT NULL "
            + "AND b.endTime IS NOT NULL")
    List<Booking> findActiveBookingsByDancerId(Long dancerId);

    @Query(
            """
                    SELECT DISTINCT b FROM Booking b
                    LEFT JOIN FETCH b.status
                    LEFT JOIN FETCH b.dancer d
                    LEFT JOIN FETCH d.user du
                    LEFT JOIN FETCH d.status
                    LEFT JOIN FETCH b.customer cu
                    LEFT JOIN FETCH cu.roles
                    LEFT JOIN FETCH cu.wallet
                    LEFT JOIN FETCH b.area
                    LEFT JOIN FETCH b.bookingExtraServices be
                    LEFT JOIN FETCH be.extraService
                    LEFT JOIN FETCH b.crewAssignments cd
                    LEFT JOIN FETCH cd.crew cr
                    LEFT JOIN FETCH cr.status
                    LEFT JOIN FETCH cd.status
                    LEFT JOIN FETCH b.bookingFeedbacks bf
                    LEFT JOIN FETCH bf.fromUser
                    LEFT JOIN FETCH bf.toUser
                    LEFT JOIN FETCH bf.status
                    LEFT JOIN FETCH b.goal
                    LEFT JOIN FETCH b.danceTypes
                    WHERE b.dancer IS NOT NULL AND cu.id = :customerUserId
                    ORDER BY b.createdAt DESC
                    """)
    List<Booking> findDancerBookingsByCustomerUserId(Long customerUserId);

    // Optimized query with status filter in database for customer dancer bookings
    @Query(
            """
                    SELECT DISTINCT b FROM Booking b
                    LEFT JOIN FETCH b.status
                    LEFT JOIN FETCH b.dancer d
                    LEFT JOIN FETCH d.user du
                    LEFT JOIN FETCH d.status
                    LEFT JOIN FETCH b.customer cu
                    LEFT JOIN FETCH cu.roles
                    LEFT JOIN FETCH cu.wallet
                    LEFT JOIN FETCH b.area
                    LEFT JOIN FETCH b.bookingExtraServices be
                    LEFT JOIN FETCH be.extraService
                    LEFT JOIN FETCH b.crewAssignments cd
                    LEFT JOIN FETCH cd.crew cr
                    LEFT JOIN FETCH cr.status
                    LEFT JOIN FETCH cd.status
                    LEFT JOIN FETCH b.bookingFeedbacks bf
                    LEFT JOIN FETCH bf.fromUser
                    LEFT JOIN FETCH bf.toUser
                    LEFT JOIN FETCH bf.status
                    LEFT JOIN FETCH b.goal
                    LEFT JOIN FETCH b.danceTypes
                    WHERE b.dancer IS NOT NULL AND cu.id = :customerUserId
                    AND (:status IS NULL OR b.status.statusName = :status)
                    ORDER BY b.createdAt DESC
                    """)
    List<Booking> findDancerBookingsByCustomerUserIdAndStatus(
            @Param("customerUserId") Long customerUserId, @Param("status") String status);

    @Query("""
    SELECT b FROM Booking b
    WHERE b.choreography.id = :choreographyId
""")
    List<Booking> findAllByChoreographyId(Long choreographyId);

    /**
     * Tìm các booking đang active (ACTIVATE, IN_PROGRESS, WORK_DONE) của một user
     * qua dancer hoặc choreography
     */
    @Query(
            """
        SELECT b FROM Booking b
        LEFT JOIN FETCH b.status
        WHERE (
            (b.dancer IS NOT NULL AND b.dancer.user.id = :userId)
            OR (b.choreography IS NOT NULL AND b.choreography.user.id = :userId)
        )
        AND b.status.statusName IN ('BOOKING_ACTIVATE', 'BOOKING_IN_PROGRESS', 'BOOKING_WORK_DONE')
    """)
    List<Booking> findActiveBookingsByProviderUserId(@Param("userId") Long userId);

    /**
     * ✅ OPTIMIZED: Query tối giản chỉ để check conflict - chỉ load bookings với BLOCKING statuses
     * Không load collections không cần thiết để tránh Cartesian product và tăng tốc độ
     * 
     * Chỉ load:
     * - status (cần để check)
     * - choreography và dancer (cần để filter)
     * - startTime, endTime, trainingSessions (cần để check conflict)
     * 
     * Không load:
     * - crewAssignments, bookingExtraServices, bookingFeedbacks, etc. (không cần cho conflict check)
     * 
     * Lưu ý: Chỉ lấy bookings của user với vai trò provider (dancer hoặc choreographer),
     * không lấy bookings của user với vai trò customer vì customer không cần check conflict.
     */
    @Query(
            """
        SELECT DISTINCT b FROM Booking b
        LEFT JOIN FETCH b.status
        LEFT JOIN FETCH b.choreography c
        LEFT JOIN FETCH b.dancer d
        LEFT JOIN FETCH b.trainingSessions ts
        LEFT JOIN FETCH ts.status
        WHERE (
            (d.user.id = :userId AND d.user.id IS NOT NULL)
            OR (c.user.id = :userId AND c.user.id IS NOT NULL)
        )
        AND b.status.statusName IN :blockingStatuses
        ORDER BY b.createdAt DESC
        """)
    List<Booking> findBlockingBookingsByUserId(
            @Param("userId") Long userId, 
            @Param("blockingStatuses") List<String> blockingStatuses);

    @Query("""
            SELECT COUNT(b) FROM Booking b WHERE b.status.statusName = :status
            """)
    Long countByStatus(String status);

    @Query("""
            SELECT COUNT(b) FROM Booking b WHERE b.bookingDate >= :time
            """)
    Long countByCreatedAtAfter(Instant time);

    @Query(
            """
            SELECT b FROM Booking b
            LEFT JOIN FETCH b.status
            LEFT JOIN FETCH b.dancer d
            LEFT JOIN FETCH d.user
            LEFT JOIN FETCH b.customer c
            LEFT JOIN FETCH c.wallet
            LEFT JOIN FETCH b.crewAssignments cd
            LEFT JOIN FETCH cd.crew cr
            LEFT JOIN FETCH cd.status
            WHERE b.status.statusName = 'BOOKING_ACTIVATE'
            AND b.activatedAt IS NOT NULL
            AND b.activatedAt <= :expiredTime
            """)
    List<Booking> findAllActivatedBefore(Instant expiredTime);

    @Query(
            """
                    SELECT b FROM Booking b
                    LEFT JOIN FETCH b.status
                    LEFT JOIN FETCH b.dancer d
                    LEFT JOIN FETCH d.user
                    LEFT JOIN FETCH b.customer c
                    LEFT JOIN FETCH c.wallet
                    LEFT JOIN FETCH b.crewAssignments cd
                    LEFT JOIN FETCH cd.crew cr
                    LEFT JOIN FETCH cr.status
                    LEFT JOIN FETCH cd.status
                    WHERE b.status.statusName = 'BOOKING_ACTIVATE'
                    AND b.dancer IS NOT NULL
                    AND b.activatedAt IS NOT NULL
                    """)
    List<Booking> findAllActivatedDancer();

    @Query(
            """
            SELECT b FROM Booking b
            LEFT JOIN FETCH b.status
            LEFT JOIN FETCH b.dancer d
            LEFT JOIN FETCH d.user
            LEFT JOIN FETCH b.customer c
            LEFT JOIN FETCH c.wallet
            LEFT JOIN FETCH b.crewAssignments cd
            LEFT JOIN FETCH cd.crew cr
            LEFT JOIN FETCH cd.status
            LEFT JOIN FETCH cr.status
            WHERE b.status.statusName = 'BOOKING_ACTIVATE'
            AND b.dancer IS NOT NULL
            AND b.activatedAt IS NOT NULL
            AND b.activatedAt <= :expiredTime
            """)
    List<Booking> findActivatedDancerBefore(Instant expiredTime);

    @Query(
            """
            SELECT b FROM Booking b
            LEFT JOIN FETCH b.status
            LEFT JOIN FETCH b.dancer d
            LEFT JOIN FETCH d.user
            LEFT JOIN FETCH b.customer c
            LEFT JOIN FETCH c.wallet
            LEFT JOIN FETCH b.bookingComplain bc
            LEFT JOIN FETCH bc.status
            WHERE b.status.statusName = 'BOOKING_WORK_DONE'
            AND b.dancer IS NOT NULL
            AND b.updatedAt <= :expiredTime
            """)
    List<Booking> findWorkDoneDancerBefore(Instant expiredTime);

    @Query(
            """
            SELECT DISTINCT b FROM Booking b
            LEFT JOIN FETCH b.status
            LEFT JOIN FETCH b.choreography c
            LEFT JOIN FETCH c.user
            LEFT JOIN FETCH b.customer
            LEFT JOIN FETCH b.trainingSessions ts
            LEFT JOIN FETCH ts.status
            WHERE b.status.statusName = 'BOOKING_ACTIVATE'
            AND b.choreography IS NOT NULL
            AND b.activatedAt IS NOT NULL
            """)
    List<Booking> findAllActivatedChoreographer();

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query(
            "UPDATE Booking b SET b.updatedAt = :updatedAt WHERE b.id = :bookingId")
    void updateUpdatedAt(
            @org.springframework.data.repository.query.Param("bookingId") Long bookingId,
            @org.springframework.data.repository.query.Param("updatedAt") Instant updatedAt);

    /**
     * Query tối giản cho cronjob - không load trainingSessions để tránh Cartesian product
     * TrainingSessions sẽ được load riêng nếu cần
     */
    @Query(
            """
            SELECT DISTINCT b FROM Booking b
            LEFT JOIN FETCH b.status
            LEFT JOIN FETCH b.choreography c
            LEFT JOIN FETCH c.user
            LEFT JOIN FETCH b.customer
            WHERE b.choreography IS NOT NULL
            ORDER BY b.createdAt DESC
            """)
    List<Booking> findChoreographerBooking();

    @Query(
            """
            SELECT d.user.id, COUNT(b.id)
            FROM Booking b
            INNER JOIN b.dancer d
            INNER JOIN b.status s
            WHERE d.user.id IN :userIds
            AND s.statusName IN :activeStatuses
            GROUP BY d.user.id
            """)
    List<Object[]> countDancerBookingsByUserIds(
            @org.springframework.data.repository.query.Param("userIds") List<Long> userIds,
            @org.springframework.data.repository.query.Param("activeStatuses") java.util.Set<String> activeStatuses);

    @Query(
            """
            SELECT c.user.id, COUNT(b.id)
            FROM Booking b
            INNER JOIN b.choreography c
            INNER JOIN b.status s
            WHERE c.user.id IN :userIds
            AND s.statusName IN :activeStatuses
            GROUP BY c.user.id
            """)
    List<Object[]> countChoreographerBookingsByUserIds(
            @org.springframework.data.repository.query.Param("userIds") List<Long> userIds,
            @org.springframework.data.repository.query.Param("activeStatuses") java.util.Set<String> activeStatuses);

    /**
     * Count active dancer bookings for a single user (optimized for canAcceptNewBooking)
     */
    @Query(
            """
            SELECT COUNT(b.id)
            FROM Booking b
            INNER JOIN b.dancer d
            INNER JOIN b.status s
            WHERE d.user.id = :userId
            AND s.statusName IN :activeStatuses
            """)
    Long countActiveDancerBookingsByUserId(
            @Param("userId") Long userId, @Param("activeStatuses") java.util.Set<String> activeStatuses);

    /**
     * Count active choreographer bookings for a single user (optimized for canAcceptNewBooking)
     */
    @Query(
            """
            SELECT COUNT(b.id)
            FROM Booking b
            INNER JOIN b.choreography c
            INNER JOIN b.status s
            WHERE c.user.id = :userId
            AND s.statusName IN :activeStatuses
            """)
    Long countActiveChoreographerBookingsByUserId(
            @Param("userId") Long userId, @Param("activeStatuses") java.util.Set<String> activeStatuses);

    @Query(
            value =
                    """
            SELECT DISTINCT id FROM (
                SELECT b.customer_id AS id
                FROM booking b
                WHERE b.created_at BETWEEN :start AND :end AND b.customer_id IS NOT NULL
                UNION
                SELECT du.id AS id
                FROM booking b
                JOIN dancer d ON b.dancer_id = d.id
                JOIN users du ON d.user_id = du.id
                WHERE b.created_at BETWEEN :start AND :end
                UNION
                SELECT cu.id AS id
                FROM booking b
                JOIN choreography ch ON b.choreography_id = ch.id
                JOIN users cu ON ch.user_id = cu.id
                WHERE b.created_at BETWEEN :start AND :end
            ) AS active_users
            """,
            nativeQuery = true)
    List<Long> findDistinctUserIdsInBookingsBetween(@Param("start") Instant start, @Param("end") Instant end);

    Long countByCreatedAtBetween(Instant start, Instant end);

    @Query(
            """
            SELECT COUNT(b) FROM Booking b
            WHERE b.status.statusName = :status
            AND b.createdAt BETWEEN :start AND :end
            """)
    Long countByStatusAndCreatedAtBetween(
            @Param("status") String status, @Param("start") Instant start, @Param("end") Instant end);

    // ============================================
    // Optimized queries for list view (minimal JOIN FETCH)
    // ============================================

    /**
     * Query tối giản cho list view - chỉ load relationships cần thiết, không load collections
     * Tránh Cartesian product từ multiple OneToMany joins
     */
    @Query(
            """
            SELECT DISTINCT b FROM Booking b
            LEFT JOIN FETCH b.status
            JOIN FETCH b.choreography c
            LEFT JOIN FETCH c.status
            LEFT JOIN FETCH c.user
            LEFT JOIN FETCH b.dancer d
            LEFT JOIN FETCH d.status
            LEFT JOIN FETCH d.user
            LEFT JOIN FETCH b.customer cu
            LEFT JOIN FETCH cu.roles
            LEFT JOIN FETCH b.area
            LEFT JOIN FETCH b.goal
            LEFT JOIN FETCH b.studentLevel
            LEFT JOIN FETCH b.danceTypes
            WHERE (c.user.id = :userId OR cu.id = :userId)
            AND (:status IS NULL OR b.status.statusName = :status)
            ORDER BY b.createdAt DESC
            """)
    List<Booking> findBookingsForListView(@Param("userId") Long userId, @Param("status") String status);

    /**
     * Query tối giản cho dancer bookings list view
     */
    @Query(
            """
            SELECT DISTINCT b FROM Booking b
            LEFT JOIN FETCH b.status
            LEFT JOIN FETCH b.dancer d
            LEFT JOIN FETCH d.user du
            LEFT JOIN FETCH d.status
            LEFT JOIN FETCH b.customer cu
            LEFT JOIN FETCH cu.roles
            LEFT JOIN FETCH b.area
            LEFT JOIN FETCH b.goal
            LEFT JOIN FETCH b.danceTypes
            WHERE du.id = :userId
            AND (:status IS NULL OR b.status.statusName = :status)
            ORDER BY b.createdAt DESC
            """)
    List<Booking> findDancerBookingsForListView(@Param("userId") Long userId, @Param("status") String status);

    /**
     * Query tối giản cho customer dancer bookings list view
     */
    @Query(
            """
            SELECT DISTINCT b FROM Booking b
            LEFT JOIN FETCH b.status
            LEFT JOIN FETCH b.dancer d
            LEFT JOIN FETCH d.user du
            LEFT JOIN FETCH d.status
            LEFT JOIN FETCH b.customer cu
            LEFT JOIN FETCH cu.roles
            LEFT JOIN FETCH b.area
            LEFT JOIN FETCH b.goal
            LEFT JOIN FETCH b.danceTypes
            WHERE b.dancer IS NOT NULL AND cu.id = :customerUserId
            AND (:status IS NULL OR b.status.statusName = :status)
            ORDER BY b.createdAt DESC
            """)
    List<Booking> findCustomerDancerBookingsForListView(
            @Param("customerUserId") Long customerUserId, @Param("status") String status);

    // ============================================
    // Batch queries for collections (load separately)
    // ============================================

    /**
     * Load bookingFeedbacks by booking IDs (batch query)
     */
    @Query(
            """
        SELECT bf FROM BookingFeedback bf
        LEFT JOIN FETCH bf.toUser
        LEFT JOIN FETCH bf.fromUser
        LEFT JOIN FETCH bf.status
        WHERE bf.booking.id IN :bookingIds
        """)
    List<BookingFeedback> findFeedbacksByBookingIds(@Param("bookingIds") List<Long> bookingIds);

    /**
     * Load trainingSessions by booking IDs (batch query)
     */
    @Query(
            """
        SELECT ts FROM TrainingSession ts
        LEFT JOIN FETCH ts.status
        WHERE ts.booking.id IN :bookingIds
        """)
    List<TrainingSession> findSessionsByBookingIds(@Param("bookingIds") List<Long> bookingIds);

    /**
     * Load crewAssignments by booking IDs (batch query)
     */
    @Query(
            """
        SELECT cd FROM BookingCrewAssignment cd
        LEFT JOIN FETCH cd.crew cr
        LEFT JOIN FETCH cr.status
        LEFT JOIN FETCH cd.status
        WHERE cd.booking.id IN :bookingIds
        """)
    List<BookingCrewAssignment> findCrewAssignmentsByBookingIds(@Param("bookingIds") List<Long> bookingIds);

    /**
     * Load bookingExtraServices by booking IDs (batch query)
     */
    @Query(
            """
        SELECT be FROM BookingExtraService be
        LEFT JOIN FETCH be.extraService
        WHERE be.booking.id IN :bookingIds
        """)
    List<BookingExtraService> findExtraServicesByBookingIds(@Param("bookingIds") List<Long> bookingIds);

    /**
     * Tìm các booking PENDING, chưa thanh toán, tạo trước thời điểm chỉ định
     * Dùng cho auto-cancel scheduler
     */
    @Query(
            """
        SELECT b FROM Booking b
        LEFT JOIN FETCH b.status
        LEFT JOIN FETCH b.customer
        LEFT JOIN FETCH b.dancer d
        LEFT JOIN FETCH d.user
        WHERE b.status.statusName = 'BOOKING_PENDING'
        AND (b.isPaid IS NULL OR b.isPaid = false)
        AND b.createdAt < :beforeTime
        """)
    List<Booking> findPendingUnpaidBookingsBefore(@Param("beforeTime") Instant beforeTime);

    /**
     * Tìm các booking đã thanh toán nhưng chưa accept (vẫn PENDING) sau 2 ngày
     * Dùng cho auto-cancel scheduler
     */
    @Query(
            """
        SELECT b FROM Booking b
        LEFT JOIN FETCH b.status
        LEFT JOIN FETCH b.customer
        LEFT JOIN FETCH b.dancer d
        LEFT JOIN FETCH d.user
        WHERE b.status.statusName = 'BOOKING_PENDING'
        AND b.isPaid = true
        AND b.createdAt < :beforeTime
        """)
    List<Booking> findPaidButNotAcceptedBookingsBefore(@Param("beforeTime") Instant beforeTime);
}
