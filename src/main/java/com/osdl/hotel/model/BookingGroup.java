package com.osdl.hotel.model;

import java.time.LocalDate;

public class BookingGroup {

    private final String bookingId;
    private final String customerName;
    private final String phoneNumber;
    private final String emailId;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final String roomSummary;
    private final int totalRooms;
    private final double totalAmount;

    public BookingGroup(
            String bookingId,
            String customerName,
            String phoneNumber,
            String emailId,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            String roomSummary,
            int totalRooms,
            double totalAmount
    ) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.emailId = emailId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.roomSummary = roomSummary;
        this.totalRooms = totalRooms;
        this.totalAmount = totalAmount;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmailId() {
        return emailId;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public String getRoomSummary() {
        return roomSummary;
    }

    public int getTotalRooms() {
        return totalRooms;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}
