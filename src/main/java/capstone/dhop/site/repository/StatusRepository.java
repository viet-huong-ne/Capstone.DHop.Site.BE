package capstone.dhop.site.repository;

import capstone.dhop.site.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatusRepository extends JpaRepository<Status, Long> {
}
