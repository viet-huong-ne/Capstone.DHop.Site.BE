package capstone.dhop.site.repository;

import capstone.dhop.site.model.CrewDanceGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CrewDanceGroupRepository extends JpaRepository<CrewDanceGroup, Long> {

    @Query("SELECT d FROM CrewDanceGroup d WHERE d.id = :id")
    Optional<CrewDanceGroup> findByCrewId(Long id);


}
