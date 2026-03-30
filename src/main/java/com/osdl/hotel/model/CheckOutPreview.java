package com.osdl.hotel.model;

import java.time.LocalDate;

public class CheckOutPreview {

    private final int roomNumber;
    private final String bookingId;
    private final String customerName;
    private final String phoneNumber;
    private final String roomTypeName;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final double finalBillAmount;

    public CheckOutPreview(
            int roomNumber,
            String bookingId,
            String customerName,
            String phoneNumber,
            String roomTypeName,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            double finalBillAmount
    ) {
        this.roomNumber = roomNumber;
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.roomTypeName = roomTypeName;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.finalBillAmount = finalBillAmount;
    }

    public int getRoomNumber() {
        return roomNumber;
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

    public String getRoomTypeName() {
        return roomTypeName;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public double getFinalBillAmount() {
        return finalBillAmount;
    }
}
