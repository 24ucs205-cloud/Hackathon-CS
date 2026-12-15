package com.hackathon.backend.service;

import com.hackathon.backend.model.User;
import com.hackathon.backend.model.enums.Role;
import com.hackathon.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        seedOrUpdate(
                "admin@hackathon.com",
                "Admin User",
                "Admin@123",
                Role.ADMIN
        );

        seedOrUpdate(
                "judge@hackathon.com",
                "Judge User",
                "Judge@123",
                Role.JUDGE
        );
    }

    private void seedOrUpdate(
            String email,
            String name,
            String rawPassword,
            Role role
    ) {

        User user = userRepository
                .findByEmail(email)
                .orElse(null);

        if (user == null) {

            user = new User();

            user.setEmail(email);
            user.setName(name);
            user.setRole(role);
            user.setPasswordHash(
                    passwordEncoder.encode(rawPassword)
            );
            user.setActive(true);

            userRepository.save(user);

            log.info(
                    "Created {} account -> {} / {}",
                    role,
                    email,
                    rawPassword
            );

        } else {

            // Update existing account password
            user.setPasswordHash(
                    passwordEncoder.encode(rawPassword)
            );

            user.setRole(role);
            user.setActive(true);

            userRepository.save(user);

            log.info(
                    "Updated {} account password -> {} / {}",
                    role,
                    email,
                    rawPassword
            );
        }
    }
}