
package com.realestate.config;

import com.realestate.entity.Admin;
import com.realestate.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Configuration
public class AdminPasswordReset {

    @Bean
    @ConditionalOnProperty(
        name = "app.admin.reset-enabled",
        havingValue = "true"
    )
    public CommandLineRunner resetAdminPassword(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            Admin admin = adminRepository.findByEmail(
                "admin@realestate.com"
            ).orElseThrow(() ->
                new RuntimeException("Admin account not found")
            );

            admin.setPassword(
                passwordEncoder.encode("Admin@12345")
            );

            adminRepository.save(admin);

            System.out.println(
                "Admin password reset successfully!"
            );
        };
    }
}

