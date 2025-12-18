package capstone.dhop.site.repository;

import capstone.dhop.site.model.StudentLevel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentLevelRepository extends JpaRepository<StudentLevel, Long> {

    @Query(
            "SELECT s FROM StudentLevel s WHERE s.choreography.id = :choreographyId AND s.isActive = true ORDER BY s.createdAt DESC")
    List<StudentLevel> findByChoreographyIdAndActive(@Param("choreographyId") Long choreographyId);

    @Query("SELECT s FROM StudentLevel s WHERE s.choreography.id = :choreographyId ORDER BY s.createdAt DESC")
    List<StudentLevel> findByChoreographyId(@Param("choreographyId") Long choreographyId);

    @Query("SELECT s FROM StudentLevel s WHERE s.id = :id AND s.choreography.id = :choreographyId")
    java.util.Optional<StudentLevel> findByIdAndChoreographyId(
            @Param("id") Long id, @Param("choreographyId") Long choreographyId);
}
