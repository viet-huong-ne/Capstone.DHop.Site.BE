package capstone.dhop.site.repository;

import capstone.dhop.site.model.DanceType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DanceTypeRepository extends JpaRepository<DanceType, Long> {
    boolean existsByTypeIgnoreCase(String type);

    @Override
    @Query("""
        SELECT d FROM DanceType d
        LEFT JOIN FETCH d.status
    """)
    List<DanceType> findAll();

    @Override
    @Query(
            """
        SELECT d FROM DanceType d
        LEFT JOIN FETCH d.status ds
        LEFT JOIN FETCH d.choreographers
        LEFT JOIN FETCH d.dancers
        WHERE d.id = :id
    """)
    Optional<DanceType> findById(Long id);
}
