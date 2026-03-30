package com.osdl.hotel.controller;

import com.osdl.hotel.model.BookingGroup;
import com.osdl.hotel.service.CheckInService;
import com.osdl.hotel.view.CheckInView;
import com.osdl.hotel.view.MainLayoutView;
import java.util.List;

public class CheckInController {

    private final CheckInService checkInService;
    private final MainLayoutView mainLayoutView;
    private final CheckInView checkInView;

    public CheckInController(CheckInService checkInService, MainLayoutView mainLayoutView, CheckInView checkInView) {
        this.checkInService = checkInService;
        this.mainLayoutView = mainLayoutView;
        this.checkInView = checkInView;

        wireHandlers();
    }

    private void wireHandlers() {
        checkInView.setSearchHandler(this::searchBookingsByPhone);
        checkInView.setGenerateRoomsHandler(this::generateRoomNumbersAndCheckIn);
    }

    public void showCheckInScreen() {
        mainLayoutView.showScreen("Check In", checkInView.getRoot());
        checkInView.showSuccess("Search booking by phone number to check in.");
    }

    private void searchBookingsByPhone(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            checkInView.showError("Phone number is required.");
            checkInView.showBookings(List.of());
            return;
        }
        if (!phoneNumber.matches("\\d{10}")) {
            checkInView.showError("Phone number must be exactly 10 digits.");
            checkInView.showBookings(List.of());
            return;
        }

        List<BookingGroup> bookings = checkInService.getBookingsByPhone(phoneNumber);
        checkInView.showBookings(bookings);
        checkInView.showSuccess("Found " + bookings.size() + " booking(s). Select one and generate room numbers.");
    }

    private void generateRoomNumbersAndCheckIn(BookingGroup bookingGroup) {
        try {
            List<String> assignedRooms = checkInService.assignRoomsAndCheckIn(bookingGroup);
            checkInView.showAssignedRooms(assignedRooms);
            checkInView.showSuccess("Check-in completed. Rooms assigned and marked occupied.");
        } catch (RuntimeException exception) {
            checkInView.showError("Failed to check in: " + exception.getMessage());
        }
    }
}
