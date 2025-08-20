package capstone.dhop.site.repository;


import capstone.dhop.site.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
}
