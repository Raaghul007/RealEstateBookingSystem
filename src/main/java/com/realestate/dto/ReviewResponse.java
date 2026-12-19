
package com.realestate.dto;

import java.time.LocalDateTime;

public class ReviewResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private Long propertyId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;

    public ReviewResponse(Long id, Long customerId,
            String customerName, Long propertyId,
            Integer rating, String comment,
            LocalDateTime createdAt) {

        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.propertyId = propertyId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public Long getPropertyId() { return propertyId; }
    public Integer getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

