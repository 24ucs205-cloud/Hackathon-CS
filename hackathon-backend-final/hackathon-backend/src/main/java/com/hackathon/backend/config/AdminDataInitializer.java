package com.hackathon.backend.config;

import com.hackathon.backend.model.User;
import com.hackathon.backend.model.enums.Role;
import com.hackathon.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class AdminDataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner createDefaultAdmin() {
        return args -> {

            String adminEmail = "admin@hackathon.com";

            User admin = userRepository.findByEmail(adminEmail)
                    .orElseGet(User::new);

            admin.setName("Hackathon Admin");
            admin.setEmail(adminEmail);
            admin.setPasswordHash(
                    passwordEncoder.encode("admin123")
            );
            admin.setRole(Role.ADMIN);
            admin.setActive(true);

            userRepository.save(admin);

            System.out.println("========================================");
            System.out.println("DEFAULT ADMIN READY");
            System.out.println("Email    : admin@hackathon.com");
            System.out.println("Password : admin123");
            System.out.println("========================================");
        };
    }
}