package capstone.dhop.site.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import capstone.dhop.site.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
