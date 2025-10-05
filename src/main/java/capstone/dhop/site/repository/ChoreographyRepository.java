package capstone.dhop.site.repository;

import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChoreographyRepository extends JpaRepository<Choreography, Long> {
    Optional<Choreography> findByUser(User user);
}
