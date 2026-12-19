
package com.realestate.dto;

public class AuthResponse {

    private String token;
    private String email;
    private String role;
    private String message;
    private Long customerId;

    // Existing constructor for admin login
    public AuthResponse(
            String token,
            String email,
            String role,
            String message) {

        this(token, email, role, message, null);
    }

    // Constructor for customer login
    public AuthResponse(
            String token,
            String email,
            String role,
            String message,
            Long customerId) {

        this.token = token;
        this.email = email;
        this.role = role;
        this.message = message;
        this.customerId = customerId;
    }

    public String getToken() {
        return token;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getMessage() {
        return message;
    }

    public Long getCustomerId() {
        return customerId;
    }
}
