package capstone.dhop.site.repository;

import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DancerRepository extends JpaRepository<Dancer, Long> {
    @Query("SELECT d FROM Dancer d WHERE d.user.id = :id")
    Optional<Dancer> findByUserId(Long id);

    boolean existsByUser(User user);

    @Query(
            """
            SELECT new capstone.dhop.site.dto.response.dancer.DancerResponse(
                d.id, d.about, d.danceCrewName, d.price, d.teamSize,
                d.yearExperience, d.bankAccount, d.businessLicense, s.statusName
            )
            FROM Dancer d
            JOIN d.status s
            WHERE d.status = :status
            """)
    Page<DancerResponse> findAllPendingApprovalDancers(Status status, Pageable pageable);
}
