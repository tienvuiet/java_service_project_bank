package ra.demo.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ra.demo.model.entity.Role;
import ra.demo.model.entity.Users;
import ra.demo.repository.RoleRepository;
import ra.demo.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap-admin.username:admin}")
    private String adminUsername;

    @Value("${app.bootstrap-admin.password}")
    private String adminPassword;

    @Value("${app.bootstrap-admin.email:admin@rikkei-bank.local}")
    private String adminEmail;

    @Value("${app.bootstrap-admin.phone:0900000000}")
    private String adminPhone;

    @Override
    public void run(String... args) {
        Role adminRole = createRoleIfMissing("ADMIN", "Quan tri vien");
        createRoleIfMissing("STAFF", "Nhan vien");
        createRoleIfMissing("CUSTOMER", "Khach hang");

        if (userRepository.findUsersByUsername(adminUsername).isEmpty()) {
            userRepository.save(Users.builder()
                    .username(adminUsername)
                    .password(passwordEncoder.encode(adminPassword))
                    .email(adminEmail)
                    .phoneNumber(adminPhone)
                    .isActive(true)
                    .isKyc(true)
                    .createdAt(LocalDateTime.now())
                    .roles(List.of(adminRole))
                    .build());
        }
    }

    private Role createRoleIfMissing(String name, String description) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name(name)
                        .description(description)
                        .build()));
    }
}
