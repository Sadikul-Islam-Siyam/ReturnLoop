package com.returnloop.config;

import com.returnloop.notification.NotificationChannel;
import com.returnloop.user.RoleRepository;
import com.returnloop.user.UserRepository;
import com.returnloop.user.entity.Role;
import com.returnloop.user.entity.RoleName;
import com.returnloop.user.entity.User;
import java.time.Clock;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(RoleRepository roleRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      Clock clock,
                      @Value("${app.admin.email:}") String adminEmail,
                      @Value("${app.admin.password:}") String adminPassword) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (RoleName roleName : RoleName.values()) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                roleRepository.save(new Role(roleName));
                log.info("Seeded role: {}", roleName);
            }
        }

        if (adminEmail != null && !adminEmail.isBlank()
                && adminPassword != null && !adminPassword.isBlank()) {
            String normalizedEmail = adminEmail.trim().toLowerCase();
            if (!userRepository.existsByEmail(normalizedEmail)) {
                Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                        .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN not seeded"));
                User admin = new User();
                admin.setEmail(normalizedEmail);
                admin.setPasswordHash(passwordEncoder.encode(adminPassword));
                admin.setFullName("System Admin");
                admin.setNotificationChannel(NotificationChannel.EMAIL);
                admin.setEnabled(true);
                admin.setCreatedAt(LocalDateTime.now(clock));
                admin.setRole(adminRole);
                userRepository.save(admin);
                log.info("Seeded admin account: {}", normalizedEmail);
            }
        }
    }
}
