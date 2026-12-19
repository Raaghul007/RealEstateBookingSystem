package com.realestate.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.realestate.entity.PropertyStatus;

public class PropertyResponse {

    private Long id;
    private String title;
    private String propertyType;
    private BigDecimal price;
    private String location;
    private String description;
    private int bedrooms;
    private int bathrooms;
    private Double area;
    private PropertyStatus status;
    private LocalDateTime createdAt;
    private String adminName;

    public PropertyResponse(Long id, String title, String propertyType,
            BigDecimal price, String location, String description,
            int bedrooms, int bathrooms, Double area,
            PropertyStatus status, LocalDateTime createdAt, String adminName) {
        this.id = id;
        this.title = title;
        this.propertyType = propertyType;
        this.price = price;
        this.location = location;
        this.description = description;
        this.bedrooms = bedrooms;
        this.bathrooms = bathrooms;
        this.area = area;
        this.status = status;
        this.createdAt = createdAt;
        this.adminName = adminName;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getPropertyType() { return propertyType; }
    public BigDecimal getPrice() { return price; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public int getBedrooms() { return bedrooms; }
    public int getBathrooms() { return bathrooms; }
    public Double getArea() { return area; }
    public PropertyStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getAdminName() { return adminName; }
}

