package capstone.dhop.site.repository;

import capstone.dhop.site.model.ChoreographerGoal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChoreographerGoalRepository extends JpaRepository<ChoreographerGoal, Long> {

    @Query(
            "SELECT g FROM ChoreographerGoal g WHERE g.choreography.id = :choreographyId AND g.isActive = true ORDER BY g.createdAt DESC")
    List<ChoreographerGoal> findByChoreographyIdAndActive(@Param("choreographyId") Long choreographyId);

    @Query("SELECT g FROM ChoreographerGoal g WHERE g.choreography.id = :choreographyId ORDER BY g.createdAt DESC")
    List<ChoreographerGoal> findByChoreographyId(@Param("choreographyId") Long choreographyId);

    @Query("SELECT g FROM ChoreographerGoal g WHERE g.id = :id AND g.choreography.id = :choreographyId")
    java.util.Optional<ChoreographerGoal> findByIdAndChoreographyId(
            @Param("id") Long id, @Param("choreographyId") Long choreographyId);
}
