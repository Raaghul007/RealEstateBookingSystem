
package com.realestate.config;

import com.realestate.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // Public frontend files
                .requestMatchers(
                    "/",
                    "/index.html",
                    "/favicon.ico",
                    "/*.html",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/uploads/**",
                    "/error"
                ).permitAll()

                // Public login and registration
                .requestMatchers(
                    "/api/customers/register",
                    "/api/customers/login",
                    "/api/admin/login"
                ).permitAll()

                // Admin APIs
                .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                // Customer APIs
                .requestMatchers("/api/bookings/**")
                    .hasRole("CUSTOMER")

                .requestMatchers("/api/payments/**")
                    .hasRole("CUSTOMER")

                .requestMatchers("/api/reviews/**")
                    .hasRole("CUSTOMER")

                // Public property browsing
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/properties",
                    "/api/properties/**"
                ).permitAll()

                // Admin property management
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/properties/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/properties/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/properties/**"
                ).hasRole("ADMIN")

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
