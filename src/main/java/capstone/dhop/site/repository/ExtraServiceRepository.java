package capstone.dhop.site.repository;

import capstone.dhop.site.model.ExtraService;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExtraServiceRepository extends JpaRepository<ExtraService, Long> {
    @Query(
            """
            SELECT DISTINCT e FROM ExtraService e
            LEFT JOIN FETCH e.status
            LEFT JOIN e.dancer d
            LEFT JOIN d.user du
            LEFT JOIN e.choreography c
            LEFT JOIN c.user cu
            WHERE (d IS NOT NULL AND du.id = :userId)
               OR (c IS NOT NULL AND cu.id = :userId)
            """)
    List<ExtraService> findByUserId(@Param("userId") Long userId);
}
