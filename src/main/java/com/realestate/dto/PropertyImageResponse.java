
package com.realestate.dto;

public class PropertyImageResponse {

    private Long id;
    private String imageUrl;
    private Long propertyId;

    public PropertyImageResponse(Long id, String imageUrl, Long propertyId) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.propertyId = propertyId;
    }

    public Long getId() {
        return id;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Long getPropertyId() {
        return propertyId;
    }
}

