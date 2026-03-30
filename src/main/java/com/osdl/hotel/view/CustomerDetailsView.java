package com.osdl.hotel.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class CustomerDetailsView {

    private final VBox root;
    private final TextField customerNameField;
    private final TextField phoneNumberField;
    private final TextField emailField;
    private final Button nextButton;
    private final Button backButton;
    private final Label statusLabel;
    private Runnable nextHandler;
    private Runnable backHandler;

    public CustomerDetailsView() {
        this.root = new VBox(14);
        this.customerNameField = new TextField();
        this.phoneNumberField = new TextField();
        this.emailField = new TextField();
        this.nextButton = new Button("Continue to Booking Summary");
        this.backButton = new Button("Back");
        this.statusLabel = new Label();

        configureLayout();
    }

    private void configureLayout() {
        root.setPadding(new Insets(10, 0, 0, 0));

        Label title = new Label("Customer Details");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        customerNameField.setPromptText("Customer Name");
        phoneNumberField.setPromptText("Phone Number");
        emailField.setPromptText("Email ID");
        phoneNumberField.setTextFormatter(new TextFormatter<>(change ->
            change.getControlNewText().matches("\\d{0,10}") ? change : null
        ));

        VBox fields = new VBox(10,
                labeledField("Customer Name", customerNameField),
                labeledField("Phone Number", phoneNumberField),
                labeledField("Email ID", emailField));

        nextButton.setStyle("-fx-background-color: #0F766E; -fx-text-fill: white; -fx-font-weight: bold;");
        nextButton.setOnAction(event -> {
            if (customerNameField.getText() == null || customerNameField.getText().isBlank()) {
                showError("Customer name is required.");
                return;
            }
            if (phoneNumberField.getText() == null || phoneNumberField.getText().isBlank()) {
                showError("Phone number is required.");
                return;
            }
            if (!phoneNumberField.getText().matches("\\d{10}")) {
                showError("Phone number must be exactly 10 digits.");
                return;
            }
            if (emailField.getText() == null || emailField.getText().isBlank()) {
                showError("Email ID is required.");
                return;
            }
            if (!emailField.getText().trim().toLowerCase().endsWith("@gmail.com")) {
                showError("Email ID must end with @gmail.com.");
                return;
            }

            if (nextHandler != null) {
                nextHandler.run();
            }
        });

        backButton.setStyle("-fx-background-color: #6B7280; -fx-text-fill: white; -fx-font-weight: bold;");
        backButton.setOnAction(event -> {
            if (backHandler != null) {
                backHandler.run();
            }
        });

        HBox buttonRow = new HBox(10, backButton, nextButton);
        buttonRow.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(title, fields, buttonRow, statusLabel);
    }

    private HBox labeledField(String labelText, TextField field) {
        Label label = new Label(labelText);
        label.setMinWidth(130);
        HBox row = new HBox(10, label, field);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    public Parent getRoot() {
        return root;
    }

    public void clearFields() {
        customerNameField.clear();
        phoneNumberField.clear();
        emailField.clear();
        statusLabel.setText("");
    }

    public String getCustomerName() {
        return customerNameField.getText();
    }

    public String getPhoneNumber() {
        return phoneNumberField.getText();
    }

    public String getEmailId() {
        return emailField.getText();
    }

    public void setNextHandler(Runnable nextHandler) {
        this.nextHandler = nextHandler;
    }

    public void setBackHandler(Runnable backHandler) {
        this.backHandler = backHandler;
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
