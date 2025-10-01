package capstone.dhop.site.configuration.application;

import capstone.dhop.site.constant.StatusConstant.User;
import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.RoleRepository;
import capstone.dhop.site.repository.StatusRepository;
import capstone.dhop.site.repository.UserRepository;
import java.util.Set;

import capstone.dhop.site.service.interfaces.StatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** This class is responsible for initializing application data at startup. */
@Configuration
@RequiredArgsConstructor
@Slf4j(topic = "Application Data Initializer")
public class ApplicationDataInitializer {

    @Bean
    ApplicationRunner applicationRunner(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            StatusRepository statusRepository, StatusService statusService) {
        return args -> {
            if (userRepository.findByEmail("admin@gmail.com").isEmpty()) {

                Role role = Role.builder().name(RoleEnum.ADMIN).build();

                roleRepository.save(role);

                StatusEnum userActive = StatusEnum.USER_ACTIVE;

                Status status = statusService.findStatusOrCreate(userActive.getType(), userActive.getName(), userActive.getDescription());

                statusRepository.save(status);

                capstone.dhop.site.model.User user = capstone.dhop.site.model.User.builder()
                        .email("admin@gmail.com")
                        .password(passwordEncoder.encode("admin"))
                        .status(status)
                        .roles(Set.of(role))
                        .active(true)
                        .build();
                userRepository.save(user);
                log.info("Admin user created with email: admin@gmail.com and password: admin");
            } else {
                log.info("Admin user already exists, skipping initialization.");
            }
        };
    }
}
