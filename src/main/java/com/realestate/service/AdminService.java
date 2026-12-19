package com.realestate.service;

import com.realestate.dto.AdminLoginRequest;
import com.realestate.dto.AdminResponse;
import com.realestate.dto.AuthResponse;
import com.realestate.entity.Admin;
import com.realestate.repository.AdminRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AdminService(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // ADMIN LOGIN
    public AuthResponse login(AdminLoginRequest request) {

        Admin admin = adminRepository
                .findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(), admin.getPassword())) {

            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtService.generateToken(
                admin.getEmail(), "ADMIN");

        return new AuthResponse(
                token,
                admin.getEmail(),
                "ADMIN",
                "Admin login successful"
        );
    }
}

