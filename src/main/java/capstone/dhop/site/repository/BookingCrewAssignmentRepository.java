package capstone.dhop.site.repository;

import capstone.dhop.site.model.BookingCrewAssignment;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingCrewAssignmentRepository extends JpaRepository<BookingCrewAssignment, Long> {

    /**
     * Đếm số lượng booking đang active của một crew member
     * Active statuses: BOOKING_ACTIVATE, BOOKING_IN_PROGRESS, BOOKING_WORK_DONE
     */
    @Query(
            """
            SELECT COUNT(bca)
            FROM BookingCrewAssignment bca
            WHERE bca.crew.id = :crewId
            AND bca.booking.status.statusName IN ('BOOKING_ACTIVATE', 'BOOKING_IN_PROGRESS', 'BOOKING_WORK_DONE')
            """)
    long countActiveBookingsForCrew(@Param("crewId") Long crewId);

    /**
     * Lấy tất cả assignments của một booking
     */
    @Query(
            """
            SELECT bca
            FROM BookingCrewAssignment bca
            LEFT JOIN FETCH bca.crew c
            LEFT JOIN FETCH c.dancer
            LEFT JOIN FETCH bca.status
            WHERE bca.booking.id = :bookingId
            """)
    List<BookingCrewAssignment> findByBookingIdWithDetails(@Param("bookingId") Long bookingId);

    /**
     * Lấy tất cả booking assignments của crew member trong các trạng thái active
     */
    @Query(
            """
            SELECT bca
            FROM BookingCrewAssignment bca
            LEFT JOIN FETCH bca.booking b
            LEFT JOIN FETCH b.status
            WHERE bca.crew.id = :crewId
            AND b.status.statusName IN ('BOOKING_ACTIVATE', 'BOOKING_IN_PROGRESS', 'BOOKING_WORK_DONE')
            """)
    List<BookingCrewAssignment> findActiveAssignmentsForCrew(@Param("crewId") Long crewId);

    /**
     * Kiểm tra xem crew có conflict lịch không
     * Trả về số lượng booking trùng lịch
     */
    @Query(
            """
            SELECT COUNT(bca)
            FROM BookingCrewAssignment bca
            WHERE bca.crew.id = :crewId
            AND bca.booking.status.statusName IN ('BOOKING_ACTIVATE', 'BOOKING_IN_PROGRESS', 'BOOKING_WORK_DONE')
            AND bca.booking.startTime < :endTime
            AND bca.booking.endTime > :startTime
            """)
    long countScheduleConflicts(
            @Param("crewId") Long crewId, @Param("startTime") Instant startTime, @Param("endTime") Instant endTime);

    /**
     * Kiểm tra xem crew có conflict lịch không (exclude một booking cụ thể)
     * Dùng khi reassign hoặc replace crew để tránh conflict với booking hiện tại
     *
     * @param crewId ID của crew member
     * @param startTime Thời gian bắt đầu
     * @param endTime Thời gian kết thúc
     * @param excludeBookingId ID của booking cần exclude (có thể null)
     * @return Số lượng booking trùng lịch (không tính excludeBookingId)
     */
    @Query(
            """
            SELECT COUNT(bca)
            FROM BookingCrewAssignment bca
            WHERE bca.crew.id = :crewId
            AND bca.booking.status.statusName IN ('BOOKING_ACTIVATE', 'BOOKING_IN_PROGRESS', 'BOOKING_WORK_DONE')
            AND bca.booking.startTime < :endTime
            AND bca.booking.endTime > :startTime
            AND (:excludeBookingId IS NULL OR bca.booking.id != :excludeBookingId)
            """)
    long countScheduleConflictsExcluding(
            @Param("crewId") Long crewId,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime,
            @Param("excludeBookingId") Long excludeBookingId);

    /**
     * Kiểm tra xem crew đã được assign vào booking chưa
     */
    @Query(
            """
            SELECT COUNT(bca) > 0
            FROM BookingCrewAssignment bca
            WHERE bca.booking.id = :bookingId
            AND bca.crew.id = :crewId
            """)
    boolean existsByBookingIdAndCrewId(@Param("bookingId") Long bookingId, @Param("crewId") Long crewId);

    /**
     * Xóa tất cả assignment theo danh sách crewIds
     * Dùng cho hard delete crew để tránh vướng FK
     */
    @Modifying
    @Query("DELETE FROM BookingCrewAssignment bca WHERE bca.crew.id IN :crewIds")
    void deleteByCrewIds(@Param("crewIds") List<Long> crewIds);

    /**
     * Đếm số lượng booking đang active cho nhiều crew members cùng lúc (batch)
     * Tránh N+1 query problem
     * Active statuses: BOOKING_ACTIVATE, BOOKING_IN_PROGRESS, BOOKING_WORK_DONE
     *
     * @param crewIds Danh sách crew IDs
     * @return Map<crewId, count> - Số booking active của mỗi crew
     */
    @Query(
            """
            SELECT bca.crew.id, COUNT(bca)
            FROM BookingCrewAssignment bca
            WHERE bca.crew.id IN :crewIds
            AND bca.booking.status.statusName IN ('BOOKING_ACTIVATE', 'BOOKING_IN_PROGRESS', 'BOOKING_WORK_DONE')
            GROUP BY bca.crew.id
            """)
    List<Object[]> countActiveBookingsForCrewsBatch(@Param("crewIds") List<Long> crewIds);
}
