package capstone.dhop.site.repository;

import capstone.dhop.site.model.StudentLevel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StudentLevelRepository extends JpaRepository<StudentLevel, Long> {

    @Query("SELECT s FROM StudentLevel s WHERE s.isActive = true ORDER BY s.createdAt DESC")
    List<StudentLevel> findActive();

    @Query("SELECT s FROM StudentLevel s ORDER BY s.createdAt DESC")
    List<StudentLevel> findAllOrdered();
}
