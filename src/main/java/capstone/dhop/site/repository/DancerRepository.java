package capstone.dhop.site.repository;

import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DancerRepository extends JpaRepository<Dancer, Long> {

    boolean existsByUser(User user);

    Optional<Dancer> findByUser(User user);
}
