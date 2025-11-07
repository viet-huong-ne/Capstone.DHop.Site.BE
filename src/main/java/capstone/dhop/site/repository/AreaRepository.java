package capstone.dhop.site.repository;

import capstone.dhop.site.model.Area;
import capstone.dhop.site.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AreaRepository extends JpaRepository<Area, Long> {
    List<Area> findAllByStatus(Status status);

    boolean existsByCity(String cityName);

    @Query(
            """
                    SELECT a FROM Area a
                    LEFT JOIN FETCH a.status
                    LEFT JOIN FETCH a.choreographers
                    LEFT JOIN FETCH a.dancers
                    LEFT JOIN FETCH a.bookings
                    LEFT JOIN FETCH a.users
                    WHERE a.id = :id
                    """)
    Optional<Area> findAllRelationWithId(Long id);
}
