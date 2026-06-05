package rapha.dev.java_app.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import rapha.dev.java_app.domain.entity.Role;
import rapha.dev.java_app.domain.entity.User;
import rapha.dev.java_app.domain.enums.RoleName;
import rapha.dev.java_app.domain.enums.UserStatus;
import rapha.dev.java_app.domain.repository.RoleRepository;
import rapha.dev.java_app.domain.repository.UserRepository;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        seedRoles();
        seedDefaultAdmin();
    }

    private void seedRoles() {
        for (RoleName roleName : RoleName.values()) {
            roleRepository.findByName(roleName).orElseGet(() -> {
                Role role = Role.builder()
                        .name(roleName)
                        .description(roleName.name().replace("ROLE_", "") + " role")
                        .build();
                log.info("Seeding role: {}", roleName);
                return roleRepository.save(role);
            });
        }
    }

    private void seedDefaultAdmin() {
        if (userRepository.existsByEmail(adminEmail)) {
            return;
        }

        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN not found"));

        User admin = User.builder()
                .firstName("Raphael")
                .lastName("Nibishaka")
                .email(adminEmail)
                .phoneNumber("+250780000000")
                .passwordHash(passwordEncoder.encode(adminPassword))
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .mustChangePassword(false)
                .roles(Set.of(adminRole))
                .build();

        userRepository.save(admin);
        log.info("Default admin user created: {}", adminEmail);
    }
}
