package capstone.dhop.site.repository;

import java.util.List;
import java.util.Optional;

import capstone.dhop.site.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByUserUUID(String userUUID);
}
