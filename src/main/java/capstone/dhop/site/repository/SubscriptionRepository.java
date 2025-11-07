package capstone.dhop.site.repository;

import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.Subscription;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    @Query("SELECT s FROM Subscription s LEFT JOIN FETCH s.status WHERE s.name = :name")
    Optional<Subscription> findByName(String name);

    boolean existsByName(String name);

    List<Subscription> getAllByStatus(Status status);
}
