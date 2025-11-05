package capstone.dhop.site.repository;

import capstone.dhop.site.model.Performance;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PerformanceRepository extends JpaRepository<Performance, Long> {
    @NotNull
    @Override
    @Query("""
            SELECT p FROM Performance p
            LEFT JOIN FETCH p.status
            LEFT JOIN FETCH p.dancer
            LEFT JOIN FETCH p.choreographer
            LEFT JOIN FETCH p.booking
            LEFT JOIN FETCH p.videos
            LEFT JOIN FETCH p.images
            WHERE p.id = :id
            """)
    Optional<Performance> findById(@NotNull Long id);
}
