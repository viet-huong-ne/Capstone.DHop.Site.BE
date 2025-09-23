package capstone.dhop.site.repository;

import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.enums.RoleEnum;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleEnum name);
}
