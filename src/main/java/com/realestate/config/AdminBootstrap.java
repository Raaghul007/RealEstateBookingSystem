package com.realestate.config;

import com.realestate.entity.Admin;
import com.realestate.repository.AdminRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrap {

    @Value("${app.admin.email:}")
    private String email;

    @Value("${app.admin.password:}")
    private String password;

    @Value("${app.admin.full-name:}")
    private String fullName;

    @Bean
    @ConditionalOnProperty(
        name = "app.admin.bootstrap-enabled",
        havingValue = "true"
    )
    public CommandLineRunner createInitialAdmin(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (email.isBlank() || password.isBlank()
                    || fullName.isBlank()) {

                throw new IllegalStateException(
                    "Admin bootstrap requires email, password and full name"
                );
            }

            if (password.length() < 8 || password.length() > 72) {
                throw new IllegalStateException(
                    "Admin password must contain 8 to 72 characters"
                );
            }

            String normalizedEmail =
                    email.trim().toLowerCase();

            if (adminRepository.existsByEmail(normalizedEmail)) {
                System.out.println(
                    "Initial admin already exists."
                );
                return;
            }

            Admin admin = new Admin();

            admin.setFullName(fullName.trim());
            admin.setEmail(normalizedEmail);
            admin.setPassword(
                passwordEncoder.encode(password)
            );

            adminRepository.save(admin);

            System.out.println(
                "Initial admin account created successfully."
            );
        };
    }
}
