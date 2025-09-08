package capstone.dhop.site.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import capstone.dhop.site.model.Role;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}
