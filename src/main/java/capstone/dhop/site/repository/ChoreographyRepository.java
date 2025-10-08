package capstone.dhop.site.repository;

import capstone.dhop.site.model.Choreography;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ChoreographyRepository extends JpaRepository<Choreography, Long> {
    @Query("SELECT ch FROM Choreography ch WHERE ch.user.id = :id")
    Optional<Choreography> findByUserId(Long id);
}
