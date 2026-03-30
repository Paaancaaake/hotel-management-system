package com.osdl.hotel.model;

import java.time.LocalDate;

public class BookingSearchInput {

    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final String adultsInput;

    public BookingSearchInput(LocalDate checkInDate, LocalDate checkOutDate, String adultsInput) {
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.adultsInput = adultsInput;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public String getAdultsInput() {
        return adultsInput;
    }
}
