
package com.realestate.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.realestate.dto.PropertyImageResponse;
import com.realestate.entity.Property;
import com.realestate.entity.PropertyImage;
import com.realestate.repository.PropertyImageRepository;
import com.realestate.repository.PropertyRepository;

@Service
public class PropertyImageService {

    private static final Path UPLOAD_PATH =
            Paths.get("uploads/property-images").toAbsolutePath().normalize();

    private static final String IMAGE_URL_PREFIX =
            "/uploads/property-images/";

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );

    private final PropertyRepository propertyRepository;
    private final PropertyImageRepository imageRepository;

    public PropertyImageService(
            PropertyRepository propertyRepository,
            PropertyImageRepository imageRepository) {
        this.propertyRepository = propertyRepository;
        this.imageRepository = imageRepository;
    }

    public PropertyImageResponse uploadImage(
            Long propertyId, MultipartFile file) {

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Property not found"));

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please select an image");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "Image size must not exceed 5 MB");
        }

        String contentType = file.getContentType();

        if (contentType == null || !ALLOWED_TYPES.containsKey(contentType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only JPG, PNG and WEBP images are allowed");
        }

        String extension = ALLOWED_TYPES.get(contentType);
        String fileName = UUID.randomUUID() + extension;

        try {
            Files.createDirectories(UPLOAD_PATH);

            Path targetPath = UPLOAD_PATH.resolve(fileName).normalize();

            if (!targetPath.startsWith(UPLOAD_PATH)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid file name");
            }

            Files.copy(file.getInputStream(), targetPath);

            PropertyImage image = new PropertyImage();
            image.setImageUrl(IMAGE_URL_PREFIX + fileName);
            image.setProperty(property);

            PropertyImage savedImage = imageRepository.save(image);

            return convertToResponse(savedImage);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to save image");
        }
    }

    public List<PropertyImageResponse> getImagesByPropertyId(Long propertyId) {

        if (!propertyRepository.existsById(propertyId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Property not found");
        }

        return imageRepository.findByPropertyId(propertyId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public void deleteImage(Long imageId) {

        PropertyImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Image not found"));

        String imageUrl = image.getImageUrl();

        if (imageUrl != null && imageUrl.startsWith(IMAGE_URL_PREFIX)) {
            String fileName = imageUrl.substring(IMAGE_URL_PREFIX.length());

            // Only allow a simple file name, not a path.
            if (!fileName.isBlank() && fileName.equals(
                    Paths.get(fileName).getFileName().toString())) {
                try {
                    Files.deleteIfExists(UPLOAD_PATH.resolve(fileName).normalize());
                } catch (IOException e) {
                    throw new ResponseStatusException(
                            HttpStatus.INTERNAL_SERVER_ERROR,
                            "Unable to delete image file");
                }
            }
        }

        imageRepository.delete(image);
    }

    private PropertyImageResponse convertToResponse(PropertyImage image) {
        return new PropertyImageResponse(
                image.getId(),
                image.getImageUrl(),
                image.getProperty().getId()
        );
    }
}

