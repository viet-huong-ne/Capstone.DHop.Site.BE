package capstone.dhop.site.repository;

import capstone.dhop.site.model.EventType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EventTypeRepository extends JpaRepository<EventType, Long> {

    @Query("SELECT e FROM EventType e WHERE e.isActive = true ORDER BY e.name ASC")
    List<EventType> findAllActive();

    @Query("SELECT e FROM EventType e ORDER BY e.name ASC")
    List<EventType> findAllOrderByName();
}

