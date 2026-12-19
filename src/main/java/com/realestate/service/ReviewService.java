
package com.realestate.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.realestate.dto.ReviewRequest;
import com.realestate.dto.ReviewResponse;
import com.realestate.entity.*;
import com.realestate.repository.*;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final CustomerRepository customerRepository;
    private final PropertyRepository propertyRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            CustomerRepository customerRepository,
            PropertyRepository propertyRepository,
            BookingRepository bookingRepository,
            PaymentRepository paymentRepository) {

        this.reviewRepository = reviewRepository;
        this.customerRepository = customerRepository;
        this.propertyRepository = propertyRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public ReviewResponse addReview(ReviewRequest request) {

        Customer customer = customerRepository.findById(
                request.getCustomerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"));

        Property property = propertyRepository.findById(
                request.getPropertyId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Property not found"));

        boolean eligible = bookingRepository
                .findByCustomerId(customer.getId())
                .stream()
                .filter(booking ->
                        booking.getProperty().getId().equals(property.getId()))
                .anyMatch(booking ->
                        booking.getStatus() == BookingStatus.CONFIRMED
                        && paymentRepository.findByBookingId(booking.getId())
                            .map(payment ->
                                payment.getStatus() == PaymentStatus.SUCCESS)
                            .orElse(false));

        if (!eligible) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A confirmed booking with successful payment is required");
        }

        if (reviewRepository.existsByCustomerIdAndPropertyId(
                customer.getId(), property.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You have already reviewed this property");
        }

        Review review = new Review();
        review.setCustomer(customer);
        review.setProperty(property);
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        Review saved = reviewRepository.save(review);

        return convertToResponse(saved);
    }

    public List<ReviewResponse> getReviewsByProperty(Long propertyId) {

        if (!propertyRepository.existsById(propertyId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Property not found");
        }

        return reviewRepository.findByPropertyId(propertyId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public Double getAverageRating(Long propertyId) {

        List<Review> reviews = reviewRepository.findByPropertyId(propertyId);

        if (reviews.isEmpty()) {
            return 0.0;
        }

        return reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
    }

    private ReviewResponse convertToResponse(Review review) {

        return new ReviewResponse(
                review.getId(),
                review.getCustomer().getId(),
                review.getCustomer().getFullName(),
                review.getProperty().getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}

