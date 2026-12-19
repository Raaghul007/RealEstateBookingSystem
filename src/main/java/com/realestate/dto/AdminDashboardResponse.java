
package com.realestate.dto;

import java.math.BigDecimal;

public class AdminDashboardResponse {

    private long totalCustomers;
    private long totalProperties;
    private long availableProperties;
    private long bookedProperties;

    private long totalBookings;
    private long pendingBookings;
    private long confirmedBookings;
    private long rejectedBookings;

    private long totalPayments;
    private long successfulPayments;

    private BigDecimal totalRevenue;

    public AdminDashboardResponse(
            long totalCustomers,
            long totalProperties,
            long availableProperties,
            long bookedProperties,
            long totalBookings,
            long pendingBookings,
            long confirmedBookings,
            long rejectedBookings,
            long totalPayments,
            long successfulPayments,
            BigDecimal totalRevenue) {

        this.totalCustomers = totalCustomers;
        this.totalProperties = totalProperties;
        this.availableProperties = availableProperties;
        this.bookedProperties = bookedProperties;
        this.totalBookings = totalBookings;
        this.pendingBookings = pendingBookings;
        this.confirmedBookings = confirmedBookings;
        this.rejectedBookings = rejectedBookings;
        this.totalPayments = totalPayments;
        this.successfulPayments = successfulPayments;
        this.totalRevenue = totalRevenue;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public long getTotalProperties() {
        return totalProperties;
    }

    public long getAvailableProperties() {
        return availableProperties;
    }

    public long getBookedProperties() {
        return bookedProperties;
    }

    public long getTotalBookings() {
        return totalBookings;
    }

    public long getPendingBookings() {
        return pendingBookings;
    }

    public long getConfirmedBookings() {
        return confirmedBookings;
    }

    public long getRejectedBookings() {
        return rejectedBookings;
    }

    public long getTotalPayments() {
        return totalPayments;
    }

    public long getSuccessfulPayments() {
        return successfulPayments;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
}
