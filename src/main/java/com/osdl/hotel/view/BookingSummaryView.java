package com.osdl.hotel.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class BookingSummaryView {

    private final VBox root;
    private final ScrollPane screenScrollPane;
    private final Button confirmBookingButton;
    private final Button backButton;
    private final Label grandTotalLabel;
    private final Label grandTotalValueLabel;
    private final VBox settlementSection;
    private final Label statusLabel;
    private final VBox summaryContent;
    private final HBox grandTotalRow;
    private final HBox buttonRow;
    private Runnable confirmHandler;
    private Runnable backHandler;

    public BookingSummaryView() {
        this.root = new VBox(14);
        this.screenScrollPane = new ScrollPane(root);
        this.confirmBookingButton = new Button("Confirm Booking");
        this.backButton = new Button("Back");
        this.grandTotalLabel = new Label("Grand Total");
        this.grandTotalValueLabel = new Label("₹0.00");
        this.settlementSection = new VBox(6);
        this.statusLabel = new Label();
        this.summaryContent = new VBox(12);
        this.grandTotalRow = new HBox(20, grandTotalLabel, grandTotalValueLabel);
        this.buttonRow = new HBox(10, backButton, confirmBookingButton);

        configureLayout();
    }

    private void configureLayout() {
        root.setPadding(new Insets(10, 0, 0, 0));

        confirmBookingButton.setStyle("-fx-background-color: #0F766E; -fx-text-fill: white; -fx-font-weight: bold;");
        confirmBookingButton.setOnAction(event -> {
            if (confirmHandler != null) {
                confirmHandler.run();
            }
        });

        backButton.setStyle("-fx-background-color: #6B7280; -fx-text-fill: white; -fx-font-weight: bold;");
        backButton.setOnAction(event -> {
            if (backHandler != null) {
                backHandler.run();
            }
        });

        grandTotalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #059669;");
        grandTotalValueLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #059669;");
        grandTotalRow.setAlignment(Pos.CENTER_LEFT);
        grandTotalRow.setPadding(new Insets(6, 0, 0, 0));

        buttonRow.setAlignment(Pos.CENTER_LEFT);
        settlementSection.setPadding(new Insets(2, 0, 2, 0));

        summaryContent.setPadding(new Insets(10));
        summaryContent.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1;");
        root.getChildren().addAll(summaryContent, grandTotalRow, settlementSection, buttonRow, statusLabel);

        screenScrollPane.setFitToWidth(true);
        screenScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        screenScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        screenScrollPane.setStyle("-fx-background: #FFFFFF; -fx-background-color: #FFFFFF;");
    }

    public Parent getRoot() {
        return screenScrollPane;
    }

    public void clear() {
        summaryContent.getChildren().clear();
        grandTotalValueLabel.setText("₹0.00");
        settlementSection.getChildren().clear();
        statusLabel.setText("");
    }

    public void setBookingItems(com.osdl.hotel.model.BookingItems bookingItems) {
        summaryContent.getChildren().clear();
        if (bookingItems == null || bookingItems.isEmpty()) {
            return;
        }

        java.util.List<com.osdl.hotel.model.BookingItem> items = bookingItems.getItems();

        com.osdl.hotel.model.BookingItem firstItem = items.get(0);
        VBox stayDetailsBox = new VBox(6,
                detailRow("Check-in:", firstItem.getCheckInDate().toString()),
                detailRow("Check-out:", firstItem.getCheckOutDate().toString())
        );
        stayDetailsBox.setPadding(new Insets(8));
        stayDetailsBox.setStyle("-fx-border-color: #D1D5DB; -fx-background-color: #FFFFFF;");
        summaryContent.getChildren().add(stayDetailsBox);
        
        for (int i = 0; i < items.size(); i++) {
            com.osdl.hotel.model.BookingItem item = items.get(i);
            
            VBox itemBox = new VBox(6);
            itemBox.setPadding(new Insets(8));
            itemBox.setStyle("-fx-border-color: #D1D5DB; -fx-background-color: #FFFFFF;");
            
            Label itemTitle = new Label("Room " + (i + 1) + ": " + item.getRoomType().getTypeName());
            itemTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
            
            itemBox.getChildren().addAll(
                    itemTitle,
                    detailRow("Quantity:", String.valueOf(item.getQuantity())),
                    detailRow("Price per Night:", "₹" + String.format("%.2f", item.getRoomType().getPrice())),
                    detailRow("Subtotal:", "₹" + String.format("%.2f", item.getSubtotal())),
                    detailRow("Tax (" + item.getTaxPercentage() + "%):", "₹" + String.format("%.2f", item.getTaxAmount())),
                    detailRowBold("Item Total:", "₹" + String.format("%.2f", item.getTotalPrice()))
            );
            
            summaryContent.getChildren().add(itemBox);
        }

        grandTotalValueLabel.setText("₹" + String.format("%.2f", bookingItems.getGrandTotal()));
    }

    public void setSettlement(com.osdl.hotel.model.ModificationSettlement settlement) {
        settlementSection.getChildren().clear();
        if (settlement == null || !settlement.isModification()) {
            return;
        }

        settlementSection.getChildren().addAll(
                detailRow("Original Bill:", "₹" + String.format("%.2f", settlement.getOriginalBillAmount())),
                detailRow("New Booking Total:", "₹" + String.format("%.2f", settlement.getNewBillAmount())),
            detailRow("Modification Charge (20%):", "₹" + String.format("%.2f", settlement.getModificationCharge())),
                detailRowBold(
                settlement.isRefund() ? "Refund Amount:" : "Extra To Be Paid:",
                        "₹" + String.format("%.2f", settlement.isRefund()
                                ? settlement.getRefundAmount()
                                : settlement.getExtraPayableAmount())
                )
        );
    }

    private HBox detailRow(String label, String value) {
        Label labelNode = new Label(label);
        labelNode.setMinWidth(140);
        Label valueNode = new Label(value);
        valueNode.setStyle("-fx-text-fill: #0F766E; -fx-font-weight: bold;");
        HBox row = new HBox(20, labelNode, valueNode);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private HBox detailRowBold(String label, String value) {
        Label labelNode = new Label(label);
        labelNode.setMinWidth(140);
        labelNode.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        Label valueNode = new Label(value);
        valueNode.setStyle("-fx-text-fill: #059669; -fx-font-weight: bold; -fx-font-size: 12px;");
        HBox row = new HBox(20, labelNode, valueNode);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    public void setConfirmHandler(Runnable confirmHandler) {
        this.confirmHandler = confirmHandler;
    }

    public void setBackHandler(Runnable backHandler) {
        this.backHandler = backHandler;
    }

    public void showSuccess(String message) {
        statusLabel.setStyle("-fx-text-fill: #166534;");
        statusLabel.setText(message);
    }

    public void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: #B91C1C;");
        statusLabel.setText(message);
    }
}
