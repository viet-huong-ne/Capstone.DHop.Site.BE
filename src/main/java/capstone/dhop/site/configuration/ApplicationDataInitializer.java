package capstone.dhop.site.configuration;

import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.RoleRepository;
import capstone.dhop.site.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

import static capstone.dhop.site.constant.ApplicationConstant.AuthConstant.*;

/**
 *
 * This class is responsible for initializing application data at startup.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j(topic = "Application Data Initializer")
public class ApplicationDataInitializer {

    @Bean
    ApplicationRunner applicationRunner(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByEmail(ADMIN_EMAIL).isEmpty()) {
                Role role = Role.builder().name(ADMIN_ROLE).build();
                roleRepository.save(role);
                User user = User.builder()
                        .email(ADMIN_EMAIL)
                        .password(passwordEncoder.encode(ADMIN_PASSWORD))
                        .roles(Set.of(role))
                        .build();
                userRepository.save(user);
                log.info("Admin user created with email: admin@gmail.com and password: admin");
            } else {
                log.info("Admin user already exists, skipping initialization.");
            }
        };
    }
}
