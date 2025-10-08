package capstone.dhop.site.repository;

import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import capstone.dhop.site.model.User;

import java.util.List;
import java.util.Optional;

public interface DancerRepository extends JpaRepository<Dancer, Long> {
    @Query("SELECT d FROM Dancer d WHERE d.user.id = :id")
    Optional<Dancer> findByUserId(Long id);

    boolean existsByUser(User user);

    List<Dancer> findAllByStatus(Status status);
}
