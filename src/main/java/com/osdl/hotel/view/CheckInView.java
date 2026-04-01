package com.osdl.hotel.view;

import java.util.List;
import java.util.function.Consumer;

import com.osdl.hotel.model.BookingGroup;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class CheckInView {

    private final VBox root;
    private final TextField phoneNumberField;
    private final Button searchButton;
    private final VBox bookingsContainer;
    private final Button generateRoomsButton;
    private final Button doneButton;
    private final VBox assignedRoomsContainer;
    private final Label statusLabel;

    private List<BookingGroup> currentBookings;
    private Integer selectedBookingIndex;
    private boolean hasSearched;

    private Consumer<String> searchHandler;
    private Consumer<BookingGroup> generateRoomsHandler;

    public CheckInView() {
        this.root = new VBox(14);
        this.phoneNumberField = new TextField();
        this.searchButton = new Button("Search Bookings");
        this.bookingsContainer = new VBox(10);
        this.generateRoomsButton = new Button("Generate Room No");
        this.doneButton = new Button("Done");
        this.assignedRoomsContainer = new VBox(6);
        this.statusLabel = new Label();
        this.currentBookings = List.of();
        this.hasSearched = false;

        configureLayout();
    }

    private void configureLayout() {
        root.setPadding(new Insets(10, 0, 0, 0));
        root.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (!(event.getTarget() instanceof Node node)) {
                clearSelection();
                return;
            }
            if (!isInsideBookingCard(node) && !isInsideSelectionControls(node)) {
                clearSelection();
            }
        });

        phoneNumberField.setPromptText("Enter 10-digit phone number");
        phoneNumberField.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,10}") ? change : null
        ));

        searchButton.setStyle("-fx-background-color: #0F766E; -fx-text-fill: white; -fx-font-weight: bold;");
        searchButton.setOnAction(event -> {
            hasSearched = true;
            refreshPostSearchVisibility();
            if (searchHandler != null) {
                searchHandler.accept(phoneNumberField.getText());
            }
        });

        VBox searchSection = new VBox(8, phoneNumberField, searchButton);
        searchSection.setMaxWidth(280);

        bookingsContainer.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1;");
        bookingsContainer.setPadding(new Insets(10));
        VBox.setVgrow(bookingsContainer, Priority.ALWAYS);
        bookingsContainer.setManaged(false);
        bookingsContainer.setVisible(false);

        generateRoomsButton.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;");
        generateRoomsButton.setOnAction(event -> {
            BookingGroup selectedBooking = getSelectedBooking();
            if (selectedBooking == null) {
                showError("Select a booking card and then click Generate Room No.");
                return;
            }
            if (generateRoomsHandler != null) {
                generateRoomsHandler.accept(selectedBooking);
            }
        });
        generateRoomsButton.setManaged(false);
        generateRoomsButton.setVisible(false);

        doneButton.setStyle("-fx-background-color: #0F766E; -fx-text-fill: white; -fx-font-weight: bold;");
        doneButton.setOnAction(event -> resetForScreenEntry());

        assignedRoomsContainer.setStyle("-fx-background-color: #EFF6FF; -fx-border-color: #93C5FD;");
        assignedRoomsContainer.setPadding(new Insets(10));
        assignedRoomsContainer.setManaged(false);
        assignedRoomsContainer.setVisible(false);

        statusLabel.setWrapText(true);
        statusLabel.setManaged(false);
        statusLabel.setVisible(false);

        root.getChildren().addAll(searchSection, bookingsContainer, generateRoomsButton, assignedRoomsContainer, statusLabel);
        rebuildBookingCards();
    }

    private void refreshPostSearchVisibility() {
        bookingsContainer.setManaged(hasSearched);
        bookingsContainer.setVisible(hasSearched);
        generateRoomsButton.setManaged(hasSearched);
        generateRoomsButton.setVisible(hasSearched);
        statusLabel.setManaged(hasSearched);
        statusLabel.setVisible(hasSearched);
    }

    private void rebuildBookingCards() {
        bookingsContainer.getChildren().clear();

        if (currentBookings == null || currentBookings.isEmpty()) {
            Label emptyState = new Label("No bookings found. Search by phone number.");
            emptyState.setStyle("-fx-text-fill: #6B7280;");
            bookingsContainer.getChildren().add(emptyState);
            return;
        }

        for (int i = 0; i < currentBookings.size(); i++) {
            bookingsContainer.getChildren().add(buildBookingCard(i, currentBookings.get(i)));
        }
    }

    private VBox buildBookingCard(int index, BookingGroup bookingGroup) {
        VBox card = new VBox(6);
        card.setUserData("BOOKING_CARD");
        card.setPadding(new Insets(10));
        card.setStyle(index == safeSelectedBookingIndex()
                ? "-fx-background-color: #DBEAFE; -fx-border-color: #93C5FD;"
                : "-fx-background-color: #FFFFFF; -fx-border-color: #E5E7EB;");

        card.getChildren().addAll(
                detailLabel("Booking ID: " + bookingGroup.getBookingId()),
                detailLabel("Customer: " + bookingGroup.getCustomerName()),
                detailLabel("Phone: " + bookingGroup.getPhoneNumber()),
                detailLabel("Email: " + bookingGroup.getEmailId()),
                detailLabel("Check-in: " + bookingGroup.getCheckInDate()),
                detailLabel("Check-out: " + bookingGroup.getCheckOutDate()),
                detailLabel("Rooms: " + bookingGroup.getRoomSummary()),
                detailLabel("Total Amount: ₹" + String.format("%.2f", bookingGroup.getTotalAmount()))
        );

        card.setOnMouseClicked(event -> {
            selectedBookingIndex = index;
            rebuildBookingCards();
            event.consume();
        });

        return card;
    }

    private Label detailLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #111827; -fx-font-size: 13px;");
        return label;
    }

    private int safeSelectedBookingIndex() {
        Integer index = selectedBookingIndex;
        if (index == null) {
            return -1;
        }
        return index;
    }

    private BookingGroup getSelectedBooking() {
        int index = safeSelectedBookingIndex();
        if (index < 0 || currentBookings == null || index >= currentBookings.size()) {
            return null;
        }
        return currentBookings.get(index);
    }

    private boolean isInsideBookingCard(Node node) {
        Node current = node;
        while (current != null) {
            if ("BOOKING_CARD".equals(current.getUserData())) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    private boolean isInsideSelectionControls(Node node) {
        Node current = node;
        while (current != null) {
            if (current == generateRoomsButton) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    private void clearSelection() {
        if (selectedBookingIndex != null) {
            selectedBookingIndex = null;
            rebuildBookingCards();
        }
    }

    public Parent getRoot() {
        return root;
    }

    public void setSearchHandler(Consumer<String> searchHandler) {
        this.searchHandler = searchHandler;
    }

    public void setGenerateRoomsHandler(Consumer<BookingGroup> generateRoomsHandler) {
        this.generateRoomsHandler = generateRoomsHandler;
    }

    public void showBookings(List<BookingGroup> bookings) {
        this.currentBookings = bookings == null ? List.of() : List.copyOf(bookings);
        this.selectedBookingIndex = null;
        hideAssignedRooms();
        rebuildBookingCards();
    }

    public void showAssignedRooms(List<String> roomAssignments) {
        assignedRoomsContainer.getChildren().clear();
        Label title = new Label("Assigned Room Numbers");
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E40AF;");
        assignedRoomsContainer.getChildren().add(title);

        for (String assignment : roomAssignments) {
            assignedRoomsContainer.getChildren().add(detailLabel(assignment));
        }

        assignedRoomsContainer.getChildren().add(doneButton);

        assignedRoomsContainer.setManaged(true);
        assignedRoomsContainer.setVisible(true);
    }

    public void hideAssignedRooms() {
        assignedRoomsContainer.getChildren().clear();
        assignedRoomsContainer.setManaged(false);
        assignedRoomsContainer.setVisible(false);
    }

    public void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: #B91C1C;");
        statusLabel.setText(message);
    }

    public void showSuccess(String message) {
        statusLabel.setStyle("-fx-text-fill: #166534;");
        statusLabel.setText(message);
    }

    public void resetForScreenEntry() {
        phoneNumberField.clear();
        currentBookings = List.of();
        selectedBookingIndex = null;
        hasSearched = false;
        hideAssignedRooms();
        statusLabel.setText("");
        refreshPostSearchVisibility();
        rebuildBookingCards();
    }
}
