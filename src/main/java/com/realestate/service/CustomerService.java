package com.realestate.service;

import com.realestate.dto.CustomerLoginRequest;
import com.realestate.dto.CustomerRegisterRequest;
import com.realestate.dto.CustomerResponse;
import com.realestate.entity.Customer;
import com.realestate.repository.CustomerRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.realestate.dto.AuthResponse;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public CustomerService(
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // CUSTOMER REGISTRATION
    public CustomerResponse registerCustomer(
            CustomerRegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        // Check duplicate email
        if (customerRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email is already registered"
            );
        }

        // Create customer object
        Customer customer = new Customer();

        customer.setFullName(request.getFullName().trim());
        customer.setEmail(email);

        // Encrypt password
        customer.setPassword(
            passwordEncoder.encode(request.getPassword())
        );

        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());

        // Save customer in MySQL
        Customer savedCustomer =
                customerRepository.save(customer);

        return new CustomerResponse(
            savedCustomer.getId(),
            savedCustomer.getFullName(),
            savedCustomer.getEmail(),
            savedCustomer.getPhone(),
            "Customer registered successfully"
        );
    }

    // CUSTOMER LOGIN

public AuthResponse login(CustomerLoginRequest request) {

    Customer customer = customerRepository
            .findByEmail(request.getEmail().toLowerCase())
            .orElseThrow(() ->
                new RuntimeException("Invalid email or password")
            );

    if (!passwordEncoder.matches(
            request.getPassword(),
            customer.getPassword())) {

        throw new RuntimeException("Invalid email or password");
    }

    String token = jwtService.generateToken(
            customer.getEmail(),
            "CUSTOMER"
    );

    return new AuthResponse(
            token,
            customer.getEmail(),
            "CUSTOMER",
            "Customer login successful",
            customer.getId()
    );
}

  }

