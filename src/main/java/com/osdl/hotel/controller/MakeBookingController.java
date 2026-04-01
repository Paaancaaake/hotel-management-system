package com.osdl.hotel.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import com.osdl.hotel.model.BookingSearchInput;
import com.osdl.hotel.model.ModificationSettlement;
import com.osdl.hotel.model.RoomType;
import com.osdl.hotel.service.BookingService;
import com.osdl.hotel.view.BookingSummaryView;
import com.osdl.hotel.view.CustomerDetailsView;
import com.osdl.hotel.view.MainLayoutView;
import com.osdl.hotel.view.MakeBookingView;

import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class MakeBookingController {

    private final BookingService bookingService;
    private final MainLayoutView mainLayoutView;
    private final MakeBookingView makeBookingView;
    private final BookingSummaryView bookingSummaryView;
    private final CustomerDetailsView customerDetailsView;
    private com.osdl.hotel.model.BookingItems currentBookingItems;
    private ModificationSettlement currentSettlement;
    private Consumer<Parent> embeddedContentHandler;

    public MakeBookingController(
            BookingService bookingService,
            MainLayoutView mainLayoutView,
            MakeBookingView makeBookingView,
            BookingSummaryView bookingSummaryView,
            CustomerDetailsView customerDetailsView
    ) {
        this.bookingService = bookingService;
        this.mainLayoutView = mainLayoutView;
        this.makeBookingView = makeBookingView;
        this.bookingSummaryView = bookingSummaryView;
        this.customerDetailsView = customerDetailsView;

        wireHandlers();
    }

    private void wireHandlers() {
        makeBookingView.setSearchHandler(this::searchAvailableRooms);
        makeBookingView.setBookHandler(this::validateAndShowCustomerDetailsScreen);
        customerDetailsView.setBackHandler(this::showMakeBookingScreenFromBack);
        customerDetailsView.setNextHandler(this::showBookingSummaryScreen);
        bookingSummaryView.setBackHandler(this::showCustomerDetailsScreen);
        bookingSummaryView.setConfirmHandler(this::handleBookingConfirmation);
    }

    public void showMakeBookingScreen() {
        makeBookingView.resetForScreenEntry();
        showMakeBookingScreenWithCurrentState();
    }

    private void showMakeBookingScreenFromBack() {
        showMakeBookingScreenWithCurrentState();
    }

    private void showMakeBookingScreenWithCurrentState() {
        mainLayoutView.showScreen("Make a Booking", makeBookingView.getRoot());
        if (bookingService.isModificationInProgress()) {
            makeBookingView.showSuccess("Modification mode enabled. Select new rooms and proceed to booking summary.");
        } else {
            makeBookingView.showSuccess("Enter booking details and search available rooms.");
        }
    }

    private void validateAndShowCustomerDetailsScreen() {
        try {
            int numberOfAdults = makeBookingView.getNumberOfAdults();
            int totalRoomCapacity = makeBookingView.getSelectedRoomCapacity();
            
            if (totalRoomCapacity == 0) {
                makeBookingView.showError("Please select at least one room.");
                return;
            }
            
            if (totalRoomCapacity < numberOfAdults) {
                makeBookingView.showError("Selected room(s) capacity (" + totalRoomCapacity + ") is less than number of adults (" + numberOfAdults + "). Please select more rooms or adjust quantities.");
                return;
            }
            
            com.osdl.hotel.model.BookingItems bookingItems = makeBookingView.getBookingItems();
            
            if (bookingItems.isEmpty()) {
                makeBookingView.showError("Please select at least one room.");
                return;
            }
            
            this.currentBookingItems = bookingItems;

            if (bookingService.isModificationInProgress()) {
                showBookingSummaryScreen();
                return;
            }

            customerDetailsView.clearFields();
            mainLayoutView.showScreen("Customer Details", customerDetailsView.getRoot());
            customerDetailsView.showSuccess("Enter your details and continue to booking summary.");
        } catch (Exception exception) {
            makeBookingView.showError("Error validating booking: " + exception.getMessage());
        }
    }

    private void showCustomerDetailsScreen() {
        if (bookingService.isModificationInProgress()) {
            if (embeddedContentHandler != null) {
                embeddedContentHandler.accept(makeBookingView.getRoot());
            } else {
                showMakeBookingScreen();
            }
            return;
        }
        mainLayoutView.showScreen("Customer Details", customerDetailsView.getRoot());
        customerDetailsView.showSuccess("Enter your details and continue to booking summary.");
    }

    private void showBookingSummaryScreen() {
        if (currentBookingItems == null || currentBookingItems.isEmpty()) {
            customerDetailsView.showError("Booking items are empty.");
            return;
        }

        bookingSummaryView.clear();
        bookingSummaryView.setBookingItems(currentBookingItems);
        currentSettlement = bookingService.calculateSettlement(currentBookingItems);
        bookingSummaryView.setSettlement(currentSettlement);

        if (bookingService.isModificationInProgress() && embeddedContentHandler != null) {
            embeddedContentHandler.accept(bookingSummaryView.getRoot());
            bookingSummaryView.showSuccess("Review modified booking details and confirm.");
            return;
        }

        mainLayoutView.showScreen("Booking Summary", bookingSummaryView.getRoot());
        bookingSummaryView.showSuccess("Review your booking details and confirm to complete the booking.");
    }

    private void handleBookingConfirmation() {
        String customerName = customerDetailsView.getCustomerName();
        String phoneNumber = customerDetailsView.getPhoneNumber();
        String emailId = customerDetailsView.getEmailId();

        try {
            bookingService.confirmBooking(currentBookingItems, customerName, phoneNumber, emailId);
            embeddedContentHandler = null;
            showMakeBookingScreen();
            currentBookingItems = null;
            currentSettlement = null;
        } catch (RuntimeException exception) {
            bookingSummaryView.showError("Failed to confirm booking: " + exception.getMessage());
        }
    }

    public void startEmbeddedModificationFlow(Consumer<Parent> embeddedContentHandler) {
        this.embeddedContentHandler = embeddedContentHandler;
        this.currentBookingItems = null;
        this.currentSettlement = null;
        makeBookingView.clearResults();
        makeBookingView.showSuccess("Modification mode enabled. Search rooms and continue in this screen.");
        if (this.embeddedContentHandler != null) {
            this.embeddedContentHandler.accept(makeBookingView.getRoot());
        }
    }

    public boolean confirmCancelModificationIfNeeded() {
        if (!bookingService.isModificationInProgress()) {
            return true;
        }

        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Cancel Modification?");
        confirmationAlert.setHeaderText("A booking modification is currently in progress.");
        confirmationAlert.setContentText(
                "You have not confirmed the modified booking yet. Do you want to cancel this modification?"
        );

        ButtonType cancelModificationButton = new ButtonType("Cancel Modification");
        ButtonType continueModificationButton = new ButtonType("Continue Modification");
        confirmationAlert.getButtonTypes().setAll(cancelModificationButton, continueModificationButton);

        Optional<ButtonType> choice = confirmationAlert.showAndWait();
        if (choice.isEmpty() || choice.get() != cancelModificationButton) {
            return false;
        }

        bookingService.cancelPendingModification();
        currentBookingItems = null;
        currentSettlement = null;
        embeddedContentHandler = null;
        makeBookingView.clearResults();
        bookingSummaryView.clear();
        customerDetailsView.clearFields();
        return true;
    }

    private void searchAvailableRooms(BookingSearchInput input) {
        try {
            LocalDate checkInDate = requiredDate(input.getCheckInDate(), "Check in date is required.");
            LocalDate checkOutDate = requiredDate(input.getCheckOutDate(), "Check out date is required.");
            parseAdults(input.getAdultsInput());

            validateDateRules(checkInDate, checkOutDate);

            List<RoomType> availableRooms = bookingService.searchAvailableRoomTypes(checkInDate, checkOutDate);
            makeBookingView.showAvailableRooms(availableRooms);
            makeBookingView.showSuccess("Found " + availableRooms.size() + " available room type(s).");
        } catch (IllegalArgumentException exception) {
            makeBookingView.showError(exception.getMessage());
            makeBookingView.clearResults();
        } catch (RuntimeException exception) {
            makeBookingView.showError("Failed to search rooms: " + exception.getMessage());
            makeBookingView.clearResults();
        }
    }

    private LocalDate requiredDate(LocalDate date, String message) {
        if (date == null) {
            throw new IllegalArgumentException(message);
        }
        return date;
    }

    private int parseAdults(String adultsInput) {
        if (adultsInput == null || adultsInput.trim().isBlank()) {
            throw new IllegalArgumentException("Number of adults is required.");
        }

        try {
            int adults = Integer.parseInt(adultsInput.trim());
            if (adults <= 0) {
                throw new IllegalArgumentException("Number of adults should be greater than 0.");
            }
            return adults;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Number of adults must be a valid integer.");
        }
    }

    private void validateDateRules(LocalDate checkInDate, LocalDate checkOutDate) {
        LocalDate today = LocalDate.now();

        if (checkInDate.isBefore(today)) {
            throw new IllegalArgumentException("Check in date should be today or later.");
        }
        if (!checkOutDate.isAfter(checkInDate)) {
            throw new IllegalArgumentException("Check out date should be after check in date.");
        }
        if (checkOutDate.isAfter(checkInDate.plusDays(30))) {
            throw new IllegalArgumentException("Check out date can be at most 30 days after check in date.");
        }
    }
}
