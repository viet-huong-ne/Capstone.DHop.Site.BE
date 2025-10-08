package capstone.dhop.site.repository;

import capstone.dhop.site.model.Area;
import capstone.dhop.site.model.Status;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AreaRepository extends JpaRepository<Area, Long> {
    List<Area> findAllByStatus(Status status);

    boolean existsByCity(String cityName);

    @Query("select a from Area a where a.city LIKE ?1 and a.status = ?2")
    List<Area> findAllByCityAndStatus(String city, Status status);

    List<Area> findAllByDancersIs(List<Long> dancers);
}
