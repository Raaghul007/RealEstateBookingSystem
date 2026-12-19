package com.realestate.controller;

import com.realestate.dto.AdminLoginRequest;
import com.realestate.dto.AdminResponse;
import com.realestate.dto.AuthResponse;
import com.realestate.service.AdminService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // ADMIN LOGIN API
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody AdminLoginRequest request) {

        return ResponseEntity.ok(adminService.login(request));
    }
}

