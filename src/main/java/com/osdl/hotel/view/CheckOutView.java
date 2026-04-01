package com.osdl.hotel.view;

import java.util.function.Consumer;

import com.osdl.hotel.model.CheckOutPreview;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.VBox;

public class CheckOutView {

    private final VBox root;
    private final TextField roomNumberField;
    private final Button showBillButton;
    private final VBox detailsSection;
    private final Label detailsLabel;
    private final Button confirmCheckOutButton;
    private final Label statusLabel;

    private Consumer<Integer> showBillHandler;
    private Consumer<Integer> confirmCheckOutHandler;

    public CheckOutView() {
        this.root = new VBox(12);
        this.roomNumberField = new TextField();
        this.showBillButton = new Button("Show Final Bill");
        this.detailsSection = new VBox(8);
        this.detailsLabel = new Label();
        this.confirmCheckOutButton = new Button("Confirm Check Out");
        this.statusLabel = new Label();

        configureLayout();
    }

    private void configureLayout() {
        root.setPadding(new Insets(10, 0, 0, 0));

        roomNumberField.setPromptText("Enter room number");
        roomNumberField.setMaxWidth(240);
        roomNumberField.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,6}") ? change : null
        ));

        showBillButton.setStyle("-fx-background-color: #0F766E; -fx-text-fill: white; -fx-font-weight: bold;");
        showBillButton.setOnAction(event -> {
            Integer roomNumber = parseRoomNumber();
            if (roomNumber == null) {
                return;
            }
            if (showBillHandler != null) {
                showBillHandler.accept(roomNumber);
            }
        });

        detailsSection.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1;");
        detailsSection.setPadding(new Insets(10));
        detailsSection.setManaged(false);
        detailsSection.setVisible(false);

        detailsLabel.setStyle("-fx-text-fill: #111827; -fx-font-size: 13px;");
        detailsLabel.setWrapText(true);

        confirmCheckOutButton.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;");
        confirmCheckOutButton.setOnAction(event -> {
            Integer roomNumber = parseRoomNumber();
            if (roomNumber == null) {
                return;
            }
            if (confirmCheckOutHandler != null) {
                confirmCheckOutHandler.accept(roomNumber);
            }
        });

        detailsSection.getChildren().addAll(detailsLabel, confirmCheckOutButton);

        statusLabel.setWrapText(true);

        root.getChildren().addAll(roomNumberField, showBillButton, detailsSection, statusLabel);
    }

    private Integer parseRoomNumber() {
        String value = roomNumberField.getText();
        if (value == null || value.isBlank()) {
            showError("Room number is required.");
            return null;
        }

        try {
            int roomNumber = Integer.parseInt(value);
            if (roomNumber <= 0) {
                showError("Room number should be greater than 0.");
                return null;
            }
            return roomNumber;
        } catch (NumberFormatException exception) {
            showError("Room number must be numeric.");
            return null;
        }
    }

    public Parent getRoot() {
        return root;
    }

    public void setShowBillHandler(Consumer<Integer> showBillHandler) {
        this.showBillHandler = showBillHandler;
    }

    public void setConfirmCheckOutHandler(Consumer<Integer> confirmCheckOutHandler) {
        this.confirmCheckOutHandler = confirmCheckOutHandler;
    }

    public void showCheckOutPreview(CheckOutPreview preview) {
        detailsLabel.setText(
                "Room Number: " + preview.getRoomNumber() + "\n"
                        + "Booking ID: " + preview.getBookingId() + "\n"
                        + "Customer: " + preview.getCustomerName() + "\n"
                        + "Phone: " + preview.getPhoneNumber() + "\n"
                        + "Room Type: " + preview.getRoomTypeName() + "\n"
                        + "Check-in: " + preview.getCheckInDate() + "\n"
                        + "Check-out: " + preview.getCheckOutDate() + "\n"
                        + "Final Bill Amount: ₹" + String.format("%.2f", preview.getFinalBillAmount())
        );
        detailsSection.setManaged(true);
        detailsSection.setVisible(true);
    }

    public void hidePreview() {
        detailsLabel.setText("");
        detailsSection.setManaged(false);
        detailsSection.setVisible(false);
    }

    public void clearRoomNumber() {
        roomNumberField.clear();
    }

    public void resetForScreenEntry() {
        clearRoomNumber();
        hidePreview();
        statusLabel.setText("");
    }

    public void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: #B91C1C;");
        statusLabel.setText(message);
    }

    public void showSuccess(String message) {
        statusLabel.setStyle("-fx-text-fill: #166534;");
        statusLabel.setText(message);
    }
}
