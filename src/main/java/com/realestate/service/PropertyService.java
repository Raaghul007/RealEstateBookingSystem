package com.realestate.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.realestate.dto.PropertyRequest;
import com.realestate.dto.PropertyResponse;
import com.realestate.entity.Admin;
import com.realestate.entity.Property;
import com.realestate.entity.PropertyStatus;
import com.realestate.repository.AdminRepository;
import com.realestate.repository.BookingRepository;
import com.realestate.repository.PropertyRepository;

@Service
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final AdminRepository adminRepository;
    private final BookingRepository bookingRepository;

    @Value("${app.admin.email:}")
    private String adminEmail;

    public PropertyService(PropertyRepository propertyRepository,
            AdminRepository adminRepository,
            BookingRepository bookingRepository) {
        this.propertyRepository = propertyRepository;
        this.adminRepository = adminRepository;
        this.bookingRepository = bookingRepository;
    }

    private Admin getInitialAdmin() {
        if (adminEmail == null || adminEmail.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Initial admin email is not configured");
        }

        return adminRepository.findByEmail(adminEmail.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin account not found"));
    }

    public PropertyResponse addProperty(PropertyRequest request) {
        Admin admin = getInitialAdmin();

        Property property = new Property();
        copyRequestToProperty(request, property);
        property.setAdmin(admin);
        property.setStatus(PropertyStatus.AVAILABLE);

        return convertToResponse(propertyRepository.save(property));
    }

    public List<PropertyResponse> getAllProperties() {
        return propertyRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public PropertyResponse getPropertyById(Long id) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Property not found"));

        return convertToResponse(property);
    }

    public PropertyResponse updateProperty(Long id, PropertyRequest request) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Property not found"));

        copyRequestToProperty(request, property);

        return convertToResponse(propertyRepository.save(property));
    }

    public void deleteProperty(Long id) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Property not found"));

        if (!bookingRepository.findByPropertyId(id).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a property that has bookings");
        }

        propertyRepository.delete(property);
    }

    public List<PropertyResponse> searchByLocation(String location) {
        return propertyRepository.findByLocationContainingIgnoreCase(location)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<PropertyResponse> searchByType(String propertyType) {
        return propertyRepository.findByPropertyTypeIgnoreCase(propertyType)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    private void copyRequestToProperty(PropertyRequest request, Property property) {
        property.setTitle(request.getTitle());
        property.setPropertyType(request.getPropertyType());
        property.setPrice(request.getPrice());
        property.setLocation(request.getLocation());
        property.setDescription(request.getDescription());
        property.setBedrooms(request.getBedrooms());
        property.setBathrooms(request.getBathrooms());
        property.setArea(request.getArea());
    }

    private PropertyResponse convertToResponse(Property property) {
        String adminName = property.getAdmin() == null
                ? null : property.getAdmin().getFullName();

        return new PropertyResponse(
                property.getId(),
                property.getTitle(),
                property.getPropertyType(),
                property.getPrice(),
                property.getLocation(),
                property.getDescription(),
                property.getBedrooms(),
                property.getBathrooms(),
                property.getArea(),
                property.getStatus(),
                property.getCreatedAt(),
                adminName);
    }
}

