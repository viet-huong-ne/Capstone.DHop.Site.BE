package capstone.dhop.site.repository;

import capstone.dhop.site.model.DanceType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DanceTypeRepository extends JpaRepository<DanceType, Long> {
    boolean existsByTypeIgnoreCase(String type);
}
