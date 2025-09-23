package capstone.dhop.site.repository;

import capstone.dhop.site.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByUserUUID(String userUUID);

    List<User> findAllByNameLike(String name);
}
