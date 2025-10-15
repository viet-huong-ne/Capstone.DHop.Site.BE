package capstone.dhop.site.repository;

import capstone.dhop.site.model.Performance;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PerformanceRepository extends JpaRepository<Performance, Long> {
    @Query("SELECT p FROM Performance p LEFT JOIN FETCH p.user LEFT JOIN FETCH p.status WHERE p.user = :user")
    List<Performance> findByUser(User user);

    @Query(
            "SELECT p FROM Performance p LEFT JOIN FETCH p.user LEFT JOIN FETCH  p.status WHERE p.user = :user AND p.status = :status")
    List<Performance> findAllByUserAndStatus(User user, Status status);
}
