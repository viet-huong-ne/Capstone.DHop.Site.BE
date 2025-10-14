package capstone.dhop.site.repository;

import capstone.dhop.site.model.CrewDanceGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CrewDanceGroupRepository extends JpaRepository<CrewDanceGroup, Long> {

    // Tìm member theo id (nếu cần)
    Optional<CrewDanceGroup> findById(Long id);

    // Tìm toàn bộ member theo dancerId (để load danh sách)
    List<CrewDanceGroup> findByDancer_Id(Long dancerId);

    // Check trùng tên trong cùng một dancer
    Optional<CrewDanceGroup> findByDancer_IdAndDancerNameIgnoreCase(Long dancerId, String dancerName);


}
