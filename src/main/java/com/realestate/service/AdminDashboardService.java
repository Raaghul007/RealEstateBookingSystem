
package com.realestate.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.realestate.dto.AdminDashboardResponse;
import com.realestate.entity.*;
import com.realestate.repository.*;

@Service
public class AdminDashboardService {

    private final CustomerRepository customerRepository;
    private final PropertyRepository propertyRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public AdminDashboardService(
            CustomerRepository customerRepository,
            PropertyRepository propertyRepository,
            BookingRepository bookingRepository,
            PaymentRepository paymentRepository) {

        this.customerRepository = customerRepository;
        this.propertyRepository = propertyRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    public AdminDashboardResponse getDashboardData() {

        long totalCustomers = customerRepository.count();

        long totalProperties = propertyRepository.count();

        long availableProperties = propertyRepository
                .findByStatus(PropertyStatus.AVAILABLE).size();

        long bookedProperties = propertyRepository
                .findByStatus(PropertyStatus.BOOKED).size();

        long totalBookings = bookingRepository.count();

        long pendingBookings = bookingRepository
                .findByStatus(BookingStatus.PENDING).size();

        long confirmedBookings = bookingRepository
                .findByStatus(BookingStatus.CONFIRMED).size();

        long rejectedBookings = bookingRepository
                .findByStatus(BookingStatus.REJECTED).size();

        long totalPayments = paymentRepository.count();

        List<Payment> successfulPaymentsList = paymentRepository
                .findByStatus(PaymentStatus.SUCCESS);

        long successfulPayments = successfulPaymentsList.size();

        BigDecimal totalRevenue = successfulPaymentsList.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new AdminDashboardResponse(
                totalCustomers,
                totalProperties,
                availableProperties,
                bookedProperties,
                totalBookings,
                pendingBookings,
                confirmedBookings,
                rejectedBookings,
                totalPayments,
                successfulPayments,
                totalRevenue
        );
    }
}
