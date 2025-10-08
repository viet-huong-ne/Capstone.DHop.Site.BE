package capstone.dhop.site.repository;

import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ChoreographyRepository extends JpaRepository<Choreography, Long> {
    @Query("SELECT ch FROM Choreography ch WHERE ch.user.id = :id")
    Optional<Choreography> findByUserId(Long id);

    @Query("""
              SELECT ch FROM Choreography ch\s
              LEFT JOIN FETCH ch.user u
              WHERE ch.status = :status
            \s""")
    List<Choreography> findALlByStatus(Status status);
}
