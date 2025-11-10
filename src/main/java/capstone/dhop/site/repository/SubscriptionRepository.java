package capstone.dhop.site.repository;

import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    boolean existsByName(String name);

    @Query("SELECT s FROM Subscription s LEFT JOIN FETCH s.permissions WHERE s.status = :status")
    List<Subscription> getAllByStatus(Status status);

    @Query("SELECT s FROM Subscription s LEFT JOIN FETCH s.permissions LEFT JOIN FETCH s.status WHERE s.id = :id")
    Optional<Subscription> findBySubscriptionId(long id);

    Optional<Subscription> findByName(String name);
}
