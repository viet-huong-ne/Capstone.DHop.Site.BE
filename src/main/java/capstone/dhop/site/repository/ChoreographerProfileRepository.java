package capstone.dhop.site.repository;

import capstone.dhop.site.model.ChoreographerProfile;
import capstone.dhop.site.model.Choreography;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ChoreographerProfileRepository extends JpaRepository<ChoreographerProfile, Long> {
    @Query(
            """
                SELECT DISTINCT p
                FROM ChoreographerProfile p
                LEFT JOIN FETCH p.experiences
                LEFT JOIN FETCH p.videos
                LEFT JOIN FETCH p.images
                LEFT JOIN FETCH p.achievements
                WHERE p.choreography = :choreography
            """)
    List<ChoreographerProfile> findByChoreography(Choreography choreography);
}
