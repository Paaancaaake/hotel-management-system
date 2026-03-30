package com.osdl.hotel.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BookingItem {
    private final RoomType roomType;
    private final int quantity;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;

    public BookingItem(RoomType roomType, int quantity, LocalDate checkInDate, LocalDate checkOutDate) {
        this.roomType = roomType;
        this.quantity = quantity;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    public double getSubtotal() {
        return roomType.getPrice() * quantity * getNumberOfNights();
    }

    public double getTaxAmount() {
        double subtotal = getSubtotal();
        if (roomType.getPrice() >= 7500) {
            return subtotal * 0.18; // 18% tax for rooms >= 7500
        } else {
            return subtotal * 0.05; // 5% tax for rooms < 7500
        }
    }

    public double getTotalPrice() {
        return getSubtotal() + getTaxAmount();
    }

    public double getTaxPercentage() {
        return roomType.getPrice() >= 7500 ? 18 : 5;
    }
}
