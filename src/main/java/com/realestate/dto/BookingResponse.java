package com.realestate.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.realestate.entity.BookingStatus;

public class BookingResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private Long propertyId;
    private String propertyTitle;
    private BigDecimal bookingAmount;
    private BookingStatus status;
    private LocalDateTime bookingDate;

    public BookingResponse(Long id, Long customerId, String customerName,
            Long propertyId, String propertyTitle,
            BigDecimal bookingAmount, BookingStatus status,
            LocalDateTime bookingDate) {

        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.propertyId = propertyId;
        this.propertyTitle = propertyTitle;
        this.bookingAmount = bookingAmount;
        this.status = status;
        this.bookingDate = bookingDate;
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public Long getPropertyId() { return propertyId; }
    public String getPropertyTitle() { return propertyTitle; }
    public BigDecimal getBookingAmount() { return bookingAmount; }
    public BookingStatus getStatus() { return status; }
    public LocalDateTime getBookingDate() { return bookingDate; }
}

