
package com.realestate.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.realestate.dto.PropertyImageResponse;
import com.realestate.service.PropertyImageService;

@RestController
@RequestMapping("/api/properties")
public class PropertyImageController {

    private final PropertyImageService imageService;

    public PropertyImageController(PropertyImageService imageService) {
        this.imageService = imageService;
    }

    // Upload property image
    @PostMapping(
        value = "/{propertyId}/images",
        consumes = "multipart/form-data"
    )
    public ResponseEntity<PropertyImageResponse> uploadImage(
            @PathVariable Long propertyId,
            @RequestParam("file") MultipartFile file) {

        PropertyImageResponse response =
                imageService.uploadImage(propertyId, file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all images for a property
    @GetMapping("/{propertyId}/images")
    public ResponseEntity<List<PropertyImageResponse>> getPropertyImages(
            @PathVariable Long propertyId) {

        List<PropertyImageResponse> images =
                imageService.getImagesByPropertyId(propertyId);

        return ResponseEntity.ok(images);
    }

    // Delete property image
    @DeleteMapping("/images/{imageId}")
    public ResponseEntity<String> deleteImage(
            @PathVariable Long imageId) {

        imageService.deleteImage(imageId);

        return ResponseEntity.ok(
                "Property image deleted successfully");
    }
}
