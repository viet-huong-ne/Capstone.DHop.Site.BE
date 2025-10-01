package capstone.dhop.site.repository;

import capstone.dhop.site.model.Status;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatusRepository extends JpaRepository<Status, Long> {
    Optional<Status> findByStatusName(String statusName);

    Optional<Status> findByStatusTypeAndStatusName(String statusType, String statusName);

    List<Status> findAllByActive(Boolean active);
}
