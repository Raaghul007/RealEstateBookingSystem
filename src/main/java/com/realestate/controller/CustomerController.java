package com.realestate.controller;

import com.realestate.dto.AuthResponse;
import com.realestate.dto.CustomerLoginRequest;
import com.realestate.dto.CustomerRegisterRequest;
import com.realestate.dto.CustomerResponse;
import com.realestate.service.CustomerService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // CUSTOMER REGISTRATION API
    @PostMapping("/register")
    public ResponseEntity<CustomerResponse> registerCustomer(
            @Valid @RequestBody CustomerRegisterRequest request) {

        CustomerResponse response =
                customerService.registerCustomer(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // CUSTOMER LOGIN API
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody CustomerLoginRequest request) {

        return ResponseEntity.ok(customerService.login(request));
    }
}
