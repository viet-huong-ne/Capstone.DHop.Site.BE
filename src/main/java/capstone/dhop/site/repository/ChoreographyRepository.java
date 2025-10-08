package capstone.dhop.site.repository;

import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Status;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ChoreographyRepository extends JpaRepository<Choreography, Long> {
    @Query("SELECT ch FROM Choreography ch WHERE ch.user.id = :id")
    Optional<Choreography> findByUserId(Long id);

    @Query(
            """
              SELECT ch FROM Choreography ch\s
              LEFT JOIN FETCH ch.user u
              WHERE ch.status = :status
            \s""")
    List<Choreography> findALlByStatus(Status status);

    @Query(
            """
                    SELECT new capstone.dhop.site.dto.response.choreographer.ChoreographerResponse
                    (c.id, c.nickName, c.about, c.price, c.yearExperience, c.bankAccount, c.businessLicense, s.statusName)
                    FROM Choreography c
                    JOIN c.status s
                    WHERE c.status = :status
                    """)
    Page<ChoreographerResponse> findAllPendingChoreographer(Status status, Pageable pageable);
}
