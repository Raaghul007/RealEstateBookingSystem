
package com.realestate.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.realestate.dto.ReviewRequest;
import com.realestate.dto.ReviewResponse;
import com.realestate.service.ReviewService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Add a property review
    @PostMapping
    public ResponseEntity<ReviewResponse> addReview(
            @Valid @RequestBody ReviewRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addReview(request));
    }

    // View reviews for a property
    @GetMapping("/property/{propertyId}")
    public ResponseEntity<List<ReviewResponse>> getReviews(
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                reviewService.getReviewsByProperty(propertyId));
    }

    // Get average property rating
    @GetMapping("/property/{propertyId}/average-rating")
    public ResponseEntity<Double> getAverageRating(
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                reviewService.getAverageRating(propertyId));
    }
}
