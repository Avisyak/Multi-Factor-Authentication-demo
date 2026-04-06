package com.mfa.demo.config;

import com.mfa.demo.entity.Role;
import com.mfa.demo.entity.User;
import com.mfa.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds one ADMIN user on first startup so there's immediately
 * something to log in with.
 *
 * admin / Admin@12345
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@mfa-demo.local")
                    .password(passwordEncoder.encode("Admin@12345"))
                    .role(Role.ROLE_ADMIN)
                    .build();
            userRepository.save(admin);
            log.info("Seeded admin user  →  username: admin  /  password: Admin@12345");
        }
    }
}
