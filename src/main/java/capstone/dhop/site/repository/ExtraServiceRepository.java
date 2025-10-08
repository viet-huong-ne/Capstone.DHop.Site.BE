package capstone.dhop.site.repository;

import capstone.dhop.site.model.ExtraService;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExtraServiceRepository extends JpaRepository<ExtraService, Long> {
    @Query("SELECT e FROM ExtraService e " + "LEFT JOIN e.dancer d "
            + "LEFT JOIN d.user du "
            + "LEFT JOIN e.choreography c "
            + "LEFT JOIN c.user cu "
            + "WHERE du.id = :userId OR cu.id = :userId")
    List<ExtraService> findByUserId(@Param("userId") Long userId);
}
