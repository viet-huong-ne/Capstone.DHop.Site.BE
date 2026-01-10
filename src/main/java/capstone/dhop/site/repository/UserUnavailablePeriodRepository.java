package capstone.dhop.site.repository;

import capstone.dhop.site.model.UserUnavailablePeriod;
import capstone.dhop.site.model.UserUnavailablePeriod.UnavailableStatus;
import capstone.dhop.site.model.UserUnavailablePeriod.UnavailableType;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserUnavailablePeriodRepository extends JpaRepository<UserUnavailablePeriod, Long> {

    // Kiểm tra có period ACTIVE không
    boolean existsByUserIdAndTypeAndStatus(Long userId, UnavailableType type, UnavailableStatus status);

    // ✅ Kiểm tra có period với status cụ thể không (bất kỳ type nào)
    boolean existsByUserIdAndStatus(Long userId, UnavailableStatus status);

    // Kiểm tra có period overlap không
    @Query(
            """
        SELECT COUNT(p) > 0 FROM UserUnavailablePeriod p
        WHERE p.user.id = :userId
        AND p.status = :status
        AND (
            (p.startDate <= :endDate AND (p.endDate IS NULL OR p.endDate >= :startDate))
        )
        """)
    boolean existsOverlappingPeriod(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") UnavailableStatus status);

    // Kiểm tra có period active cho ngày cụ thể
    @Query(
            """
        SELECT COUNT(p) > 0 FROM UserUnavailablePeriod p
        WHERE p.user.id = :userId
        AND p.status = 'ACTIVE'
        AND p.startDate <= :date
        AND (p.endDate IS NULL OR p.endDate >= :date)
        """)
    boolean existsActivePeriodForDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    // Kiểm tra có period active trong khoảng thời gian
    @Query(
            """
        SELECT COUNT(p) > 0 FROM UserUnavailablePeriod p
        WHERE p.user.id = :userId
        AND p.status = 'ACTIVE'
        AND (
            (p.startDate <= :endDate AND (p.endDate IS NULL OR p.endDate >= :startDate))
        )
        """)
    boolean existsActivePeriodForDateRange(
            @Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Lấy tất cả periods của user
    List<UserUnavailablePeriod> findByUserIdOrderByStartDateDesc(Long userId);

    // Lấy periods ACTIVE của user
    List<UserUnavailablePeriod> findByUserIdAndStatusOrderByStartDateDesc(Long userId, UnavailableStatus status);

    // Lấy periods bắt đầu vào ngày cụ thể
    @Query(
            """
        SELECT p FROM UserUnavailablePeriod p
        WHERE p.startDate = :date
        AND p.status = :status
        """)
    List<UserUnavailablePeriod> findByStartDateAndStatus(
            @Param("date") LocalDate date, @Param("status") UnavailableStatus status);

    // Lấy SHORT_TERM periods kết thúc vào ngày cụ thể
    @Query(
            """
        SELECT p FROM UserUnavailablePeriod p
        WHERE p.endDate = :date
        AND p.status = :status
        AND p.type = :type
        """)
    List<UserUnavailablePeriod> findByEndDateAndStatusAndType(
            @Param("date") LocalDate date,
            @Param("status") UnavailableStatus status,
            @Param("type") UnavailableType type);
}
