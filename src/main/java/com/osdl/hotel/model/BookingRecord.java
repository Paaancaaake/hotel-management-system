package com.osdl.hotel.model;

import java.time.LocalDate;

public class BookingRecord {

    private final String bookingId;
    private final String roomTypeName;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final int quantity;
    private final String customerName;
    private final String phoneNumber;
    private final String emailId;

    public BookingRecord(
            String bookingId,
            String roomTypeName,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            int quantity,
            String customerName,
            String phoneNumber,
            String emailId
    ) {
        this.bookingId = bookingId;
        this.roomTypeName = roomTypeName;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.quantity = quantity;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.emailId = emailId;
    }

    public BookingRecord(
            String roomTypeName,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            int quantity,
            String customerName,
            String phoneNumber,
            String emailId
    ) {
        this(
                roomTypeName + "|" + checkInDate + "|" + checkOutDate + "|" + quantity + "|" + phoneNumber + "|" + customerName,
                roomTypeName,
                checkInDate,
                checkOutDate,
                quantity,
                customerName,
                phoneNumber,
                emailId
        );
    }

    public String getBookingId() {
        return bookingId;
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

    public int getQuantity() {
        return quantity;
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

    public boolean overlaps(LocalDate requestedCheckIn, LocalDate requestedCheckOut) {
        return checkInDate.isBefore(requestedCheckOut) && checkOutDate.isAfter(requestedCheckIn);
    }

    public boolean isSameBooking(BookingRecord other) {
        if (other == null) {
            return false;
        }
        return bookingId.equals(other.bookingId)
            && roomTypeName.equals(other.roomTypeName)
                && checkInDate.equals(other.checkInDate)
                && checkOutDate.equals(other.checkOutDate)
                && quantity == other.quantity
                && customerName.equals(other.customerName)
                && phoneNumber.equals(other.phoneNumber)
                && emailId.equals(other.emailId);
    }
}
