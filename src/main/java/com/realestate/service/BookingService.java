
package com.realestate.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.realestate.dto.BookingRequest;
import com.realestate.dto.BookingResponse;
import com.realestate.entity.Booking;
import com.realestate.entity.BookingStatus;
import com.realestate.entity.Customer;
import com.realestate.entity.Property;
import com.realestate.entity.PropertyStatus;
import com.realestate.repository.BookingRepository;
import com.realestate.repository.CustomerRepository;
import com.realestate.repository.PropertyRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final PropertyRepository propertyRepository;

    public BookingService(
            BookingRepository bookingRepository,
            CustomerRepository customerRepository,
            PropertyRepository propertyRepository) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.propertyRepository = propertyRepository;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"));

        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Property not found"));

        if (property.getStatus() != PropertyStatus.AVAILABLE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Property is not available");
        }

        boolean alreadyBooked = bookingRepository
                .findByPropertyId(property.getId())
                .stream()
                .anyMatch(booking ->
                        booking.getStatus() == BookingStatus.PENDING ||
                        booking.getStatus() == BookingStatus.CONFIRMED);

        if (alreadyBooked) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This property already has a pending or confirmed booking");
        }

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setProperty(property);
        booking.setBookingAmount(property.getPrice());
        booking.setStatus(BookingStatus.PENDING);
        

        Booking savedBooking = bookingRepository.save(booking);

        return convertToResponse(savedBooking);
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public List<BookingResponse> getCustomerBookings(Long customerId) {

        if (!customerRepository.existsById(customerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Customer not found");
        }

        return bookingRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public BookingResponse updateBookingStatus(
            Long bookingId, BookingStatus newStatus) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found"));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending bookings can be updated");
        }

        if (newStatus != BookingStatus.CONFIRMED &&
                newStatus != BookingStatus.REJECTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Admin can only confirm or reject a pending booking");
        }

        booking.setStatus(newStatus);

        Property property = booking.getProperty();

        if (newStatus == BookingStatus.CONFIRMED) {
            property.setStatus(PropertyStatus.BOOKED);
        }

        propertyRepository.save(property);

        Booking updatedBooking = bookingRepository.save(booking);

        return convertToResponse(updatedBooking);
    }

    private BookingResponse convertToResponse(Booking booking) {

        return new BookingResponse(
                booking.getId(),
                booking.getCustomer().getId(),
                booking.getCustomer().getFullName(),
                booking.getProperty().getId(),
                booking.getProperty().getTitle(),
                booking.getBookingAmount(),
                booking.getStatus(),
                booking.getBookingDate()
        );
    }
}
