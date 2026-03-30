package com.osdl.hotel.controller;

import com.osdl.hotel.model.BookingGroup;
import com.osdl.hotel.model.SidebarOption;
import com.osdl.hotel.service.BookingService;
import com.osdl.hotel.view.MainLayoutView;
import com.osdl.hotel.view.ManageBookingView;
import java.util.List;

public class ManageBookingController {

    private final BookingService bookingService;
    private final MainLayoutView mainLayoutView;
    private final ManageBookingView manageBookingView;
    private final MakeBookingController makeBookingController;
    private BookingGroup pendingCancellationBooking;

    public ManageBookingController(
            BookingService bookingService,
            MainLayoutView mainLayoutView,
            ManageBookingView manageBookingView,
            MakeBookingController makeBookingController
    ) {
        this.bookingService = bookingService;
        this.mainLayoutView = mainLayoutView;
        this.manageBookingView = manageBookingView;
        this.makeBookingController = makeBookingController;

        wireHandlers();
    }

    private void wireHandlers() {
        manageBookingView.setSearchHandler(this::searchBookingsByPhone);
        manageBookingView.setCancelHandler(this::cancelBooking);
        manageBookingView.setConfirmCancellationHandler(this::confirmCancellation);
        manageBookingView.setModifyHandler(this::modifyBooking);
    }

    public void showManageBookingScreen() {
        mainLayoutView.showScreen("Manage Booking", manageBookingView.getRoot());
        manageBookingView.clearEmbeddedFlow();
        manageBookingView.hideCancellationPreview();
        pendingCancellationBooking = null;
        manageBookingView.showSuccess("Search bookings by phone number.");
    }

    private void searchBookingsByPhone(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            manageBookingView.showError("Phone number is required.");
            manageBookingView.showBookings(List.of());
            return;
        }
        if (!phoneNumber.matches("\\d{10}")) {
            manageBookingView.showError("Phone number must be exactly 10 digits.");
            manageBookingView.showBookings(List.of());
            return;
        }

        List<BookingGroup> bookings = bookingService.getBookingsByPhone(phoneNumber);
        manageBookingView.showBookings(bookings);
        manageBookingView.hideCancellationPreview();
        pendingCancellationBooking = null;
        manageBookingView.showSuccess("Found " + bookings.size() + " booking(s). Select a row to cancel or modify.");
    }

    private void cancelBooking(BookingGroup bookingGroup) {
        try {
            pendingCancellationBooking = bookingGroup;

            double refundAmount = bookingService.calculateCancellationRefund(bookingGroup);
            long daysBeforeCheckIn = java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), bookingGroup.getCheckInDate());
            int refundPercentage = daysBeforeCheckIn < 7 ? 50 : 75;

            manageBookingView.showCancellationPreview(refundAmount, refundPercentage);
        } catch (RuntimeException exception) {
            pendingCancellationBooking = null;
            manageBookingView.hideCancellationPreview();
            manageBookingView.showError("Cancellation not allowed: " + exception.getMessage());
        }
    }

    private void confirmCancellation() {
        if (pendingCancellationBooking == null) {
            manageBookingView.showError("Select a booking row and click Cancel Booking first.");
            return;
        }

        try {
            bookingService.cancelBooking(pendingCancellationBooking);
            pendingCancellationBooking = null;
            manageBookingView.hideCancellationPreview();
            mainLayoutView.markActiveOption(SidebarOption.DASHBOARD);
            mainLayoutView.showPlaceholderMessage(
                    SidebarOption.DASHBOARD.getDisplayName(),
                    "Booking cancelled successfully. Returning to Dashboard."
            );
        } catch (RuntimeException exception) {
            manageBookingView.showError("Failed to cancel booking: " + exception.getMessage());
        }
    }

    private void modifyBooking(BookingGroup bookingGroup) {
        try {
            pendingCancellationBooking = null;
            manageBookingView.hideCancellationPreview();
            bookingService.startModification(bookingGroup);
            makeBookingController.startEmbeddedModificationFlow(manageBookingView::showEmbeddedFlow);
            manageBookingView.showSuccess("Modification started. Complete the new booking below.");
        } catch (RuntimeException exception) {
            manageBookingView.showError("Failed to start modification: " + exception.getMessage());
        }
    }
}
