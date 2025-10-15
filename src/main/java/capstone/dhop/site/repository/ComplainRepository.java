package capstone.dhop.site.repository;

import capstone.dhop.site.model.Complain;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplainRepository extends JpaRepository<Complain, Long> {
}
