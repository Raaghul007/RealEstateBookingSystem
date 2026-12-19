package com.realestate.dto;

public class CustomerResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String message;

    public CustomerResponse() {
    }

    public CustomerResponse(Long id, String fullName,
                            String email, String phone,
                            String message) {

        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getMessage() {
        return message;
    }
}

