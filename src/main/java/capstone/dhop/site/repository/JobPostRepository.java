package capstone.dhop.site.repository;

import capstone.dhop.site.model.JobPost;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.JobPostStatus;
import capstone.dhop.site.model.enums.JobProviderType;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobPostRepository extends JpaRepository<JobPost, Long> {

    Page<JobPost> findByPostedByAndStatusIn(User postedBy, List<JobPostStatus> statuses, Pageable pageable);

    @Query(
            """
            SELECT jp FROM JobPost jp
            LEFT JOIN jp.area a
            WHERE jp.status = :status
            AND jp.providerType = :providerType
            AND (:areaId IS NULL OR a.id = :areaId)
            AND (:eventDateFrom IS NULL OR jp.eventDate >= :eventDateFrom)
            AND (:eventDateTo IS NULL OR jp.eventDate <= :eventDateTo)
            """)
    List<JobPost> searchOpenJobsForProvider(
            @Param("status") JobPostStatus status,
            @Param("providerType") JobProviderType providerType,
            @Param("areaId") Long areaId,
            @Param("eventDateFrom") LocalDate eventDateFrom,
            @Param("eventDateTo") LocalDate eventDateTo,
            Pageable pageable);

    /**
     * Phiên bản có pagination thực sự (Page) cho các API provider xem danh sách job post đang mở.
     *
     * LƯU Ý: Không dùng FETCH JOIN để tránh lỗi pagination với JPA và tránh nhân bản dòng.
     * Nếu cần eager load thêm quan hệ, hãy làm bằng batch/EntityGraph hoặc initialize có kiểm soát
     * trong service thay vì fetch join ở đây.
     */
    @Query(
            value =
                    """
                    SELECT jp FROM JobPost jp
                    LEFT JOIN jp.area a
                    WHERE jp.status = :status
                    AND jp.providerType = :providerType
                    AND (:areaId IS NULL OR a.id = :areaId)
                    AND (jp.expiresAt IS NULL OR jp.expiresAt > :now)
                    """,
            countQuery =
                    """
                    SELECT COUNT(jp) FROM JobPost jp
                    LEFT JOIN jp.area a
                    WHERE jp.status = :status
                    AND jp.providerType = :providerType
                    AND (:areaId IS NULL OR a.id = :areaId)
                    AND (jp.expiresAt IS NULL OR jp.expiresAt > :now)
                    """)
    Page<JobPost> searchOpenJobsForProviderPaged(
            @Param("status") JobPostStatus status,
            @Param("providerType") JobProviderType providerType,
            @Param("areaId") Long areaId,
            @Param("now") Instant now,
            Pageable pageable);

    /**
     * Tìm các job post đã hết hạn nhưng chưa được đánh dấu là EXPIRED.
     * Dùng cho scheduled job để tự động đánh dấu và gửi thông báo.
     */
    /**
     * Query tối giản cho cronjob - không load applications để tránh Cartesian product
     * Applications sẽ được load riêng nếu cần
     */
    @Query(
            """
            SELECT DISTINCT jp FROM JobPost jp
            LEFT JOIN FETCH jp.postedBy
            WHERE jp.status = :status
            AND jp.expiresAt IS NOT NULL
            AND jp.expiresAt < :now
            """)
    List<JobPost> findByStatusAndExpiresAtBefore(@Param("status") JobPostStatus status, @Param("now") Instant now);
}
