package com.osdl.hotel.view;

import java.util.List;
import java.util.function.Consumer;

import com.osdl.hotel.model.BookingGroup;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class ManageBookingView {

    private final VBox root;
    private final TextField phoneNumberField;
    private final Button searchButton;
    private final VBox rowsContainer;
    private final Button cancelBookingButton;
    private final Button modifyBookingButton;
    private final VBox cancellationSection;
    private final Label refundLabel;
    private final Button confirmCancellationButton;
    private final VBox embeddedFlowSection;
    private final Label embeddedFlowTitle;
    private final Label statusLabel;

    private List<BookingGroup> currentBookings;
    private Integer selectedRowIndex;
    private boolean hasSearched;

    private Consumer<String> searchHandler;
    private Consumer<BookingGroup> cancelHandler;
    private Runnable confirmCancellationHandler;
    private Consumer<BookingGroup> modifyHandler;

    public ManageBookingView() {
        this.root = new VBox(14);
        this.phoneNumberField = new TextField();
        this.searchButton = new Button("Search Bookings");
        this.rowsContainer = new VBox(0);
        this.cancelBookingButton = new Button("Cancel Booking");
        this.modifyBookingButton = new Button("Modify Booking");
        this.cancellationSection = new VBox(8);
        this.refundLabel = new Label();
        this.confirmCancellationButton = new Button("Confirm Cancellation");
        this.embeddedFlowSection = new VBox(10);
        this.embeddedFlowTitle = new Label("Modify Booking");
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
            if (!isInsideBookingRow(node) && !isInsideSelectionControls(node)) {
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

        HBox searchRow = new HBox(10, phoneNumberField, searchButton);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        rowsContainer.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1;");
        rowsContainer.setPadding(new Insets(0));
        VBox.setVgrow(rowsContainer, Priority.ALWAYS);
        rowsContainer.setManaged(false);
        rowsContainer.setVisible(false);

        cancelBookingButton.setStyle("-fx-background-color: #DC2626; -fx-text-fill: white; -fx-font-weight: bold;");
        cancelBookingButton.setOnAction(event -> {
            BookingGroup selected = getSelectedBooking();
            if (selected == null) {
                showError("Select a booking row and then click Cancel Booking.");
                return;
            }
            if (cancelHandler != null) {
                cancelHandler.accept(selected);
            }
        });

        modifyBookingButton.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;");
        modifyBookingButton.setOnAction(event -> {
            BookingGroup selected = getSelectedBooking();
            if (selected == null) {
                showError("Select a booking row and then click Modify Booking.");
                return;
            }
            if (modifyHandler != null) {
                modifyHandler.accept(selected);
            }
        });

        HBox actionButtons = new HBox(10, cancelBookingButton, modifyBookingButton);
        actionButtons.setAlignment(Pos.CENTER_LEFT);
        actionButtons.setManaged(false);
        actionButtons.setVisible(false);

        cancellationSection.setStyle("-fx-background-color: #FEF2F2; -fx-border-color: #FCA5A5;");
        cancellationSection.setPadding(new Insets(10));
        cancellationSection.setManaged(false);
        cancellationSection.setVisible(false);

        refundLabel.setStyle("-fx-text-fill: #991B1B; -fx-font-weight: bold;");

        confirmCancellationButton.setStyle("-fx-background-color: #B91C1C; -fx-text-fill: white; -fx-font-weight: bold;");
        confirmCancellationButton.setOnAction(event -> {
            if (confirmCancellationHandler != null) {
                confirmCancellationHandler.run();
            }
        });
        cancellationSection.getChildren().addAll(refundLabel, confirmCancellationButton);

        embeddedFlowTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        embeddedFlowSection.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D1D5DB;");
        embeddedFlowSection.setPadding(new Insets(10));
        embeddedFlowSection.setVisible(false);
        embeddedFlowSection.setManaged(false);

        statusLabel.setWrapText(true);
        statusLabel.setManaged(false);
        statusLabel.setVisible(false);

        root.getChildren().addAll(searchRow, rowsContainer, actionButtons, cancellationSection, embeddedFlowSection, statusLabel);
        rebuildRows();
    }

    private void refreshPostSearchVisibility() {
        rowsContainer.setManaged(hasSearched);
        rowsContainer.setVisible(hasSearched);
        statusLabel.setManaged(hasSearched);
        statusLabel.setVisible(hasSearched);

        boolean hasBookings = hasSearched && currentBookings != null && !currentBookings.isEmpty();
        Node actionNode = root.getChildren().get(2);
        actionNode.setManaged(hasBookings);
        actionNode.setVisible(hasBookings);
    }

    private void rebuildRows() {
        rowsContainer.getChildren().clear();
        rowsContainer.getChildren().add(buildHeaderRow());

        if (currentBookings == null || currentBookings.isEmpty()) {
            Label empty = new Label("No bookings found for this phone number.");
            empty.setPadding(new Insets(12));
            empty.setStyle("-fx-text-fill: #6B7280;");
            rowsContainer.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < currentBookings.size(); i++) {
            rowsContainer.getChildren().add(buildDataRow(i, currentBookings.get(i)));
        }
    }

    private GridPane buildHeaderRow() {
        GridPane header = new GridPane();
        header.setPadding(new Insets(10, 12, 10, 12));
        header.setHgap(12);
        header.setStyle("-fx-background-color: #E5E7EB; -fx-border-color: #CBD5E1;");

        header.add(headerLabel("Room Type"), 0, 0);
        header.add(headerLabel("Check-in"), 1, 0);
        header.add(headerLabel("Check-out"), 2, 0);
        header.add(headerLabel("Total Rooms"), 3, 0);
        header.add(headerLabel("Customer"), 4, 0);

        header.getColumnConstraints().addAll(
                columnConstraint(22),
                columnConstraint(18),
                columnConstraint(18),
                columnConstraint(12),
                columnConstraint(30)
        );

        return header;
    }

    private GridPane buildDataRow(int rowIndex, BookingGroup bookingGroup) {
        GridPane row = new GridPane();
        row.setPadding(new Insets(10, 12, 10, 12));
        row.setHgap(12);
        row.setUserData("BOOKING_ROW");
        row.setStyle(rowStyle(rowIndex, rowIndex == safeSelectedRowIndex()));

        row.add(dataLabel(bookingGroup.getRoomSummary()), 0, 0);
        row.add(dataLabel(bookingGroup.getCheckInDate().toString()), 1, 0);
        row.add(dataLabel(bookingGroup.getCheckOutDate().toString()), 2, 0);
        row.add(dataLabel(String.valueOf(bookingGroup.getTotalRooms())), 3, 0);
        row.add(dataLabel(bookingGroup.getCustomerName()), 4, 0);

        row.getColumnConstraints().addAll(
                columnConstraint(22),
                columnConstraint(18),
                columnConstraint(18),
                columnConstraint(12),
                columnConstraint(30)
        );

        row.setOnMouseClicked(event -> {
            selectedRowIndex = rowIndex;
            rebuildRows();
            event.consume();
        });

        return row;
    }

    private javafx.scene.layout.ColumnConstraints columnConstraint(double widthPercent) {
        javafx.scene.layout.ColumnConstraints constraints = new javafx.scene.layout.ColumnConstraints();
        constraints.setPercentWidth(widthPercent);
        constraints.setFillWidth(true);
        constraints.setHgrow(Priority.SOMETIMES);
        return constraints;
    }

    private String rowStyle(int rowIndex, boolean selected) {
        if (selected) {
            return "-fx-background-color: #DBEAFE; -fx-border-color: #93C5FD;";
        }
        if (rowIndex % 2 == 0) {
            return "-fx-background-color: #FFFFFF; -fx-border-color: #E5E7EB;";
        }
        return "-fx-background-color: #F1F5F9; -fx-border-color: #E5E7EB;";
    }

    private Label headerLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        return label;
    }

    private Label dataLabel(String text) {
        Label label = new Label(text == null ? "" : text);
        label.setStyle("-fx-font-size: 14px; -fx-text-fill: #111827;");
        return label;
    }

    private int safeSelectedRowIndex() {
        Integer index = selectedRowIndex;
        if (index == null) {
            return -1;
        }
        return index;
    }

    private BookingGroup getSelectedBooking() {
        int index = safeSelectedRowIndex();
        if (index < 0 || currentBookings == null || index >= currentBookings.size()) {
            return null;
        }
        return currentBookings.get(index);
    }

    private boolean isInsideBookingRow(Node node) {
        Node current = node;
        while (current != null) {
            if ("BOOKING_ROW".equals(current.getUserData())) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    private boolean isInsideSelectionControls(Node node) {
        Node current = node;
        while (current != null) {
            if (current == cancelBookingButton || current == modifyBookingButton) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    private void clearSelection() {
        if (selectedRowIndex != null) {
            selectedRowIndex = null;
            rebuildRows();
        }
    }

    public Parent getRoot() {
        return root;
    }

    public void setSearchHandler(Consumer<String> searchHandler) {
        this.searchHandler = searchHandler;
    }

    public void setCancelHandler(Consumer<BookingGroup> cancelHandler) {
        this.cancelHandler = cancelHandler;
    }

    public void setConfirmCancellationHandler(Runnable confirmCancellationHandler) {
        this.confirmCancellationHandler = confirmCancellationHandler;
    }

    public void setModifyHandler(Consumer<BookingGroup> modifyHandler) {
        this.modifyHandler = modifyHandler;
    }

    public void showBookings(List<BookingGroup> bookings) {
        this.currentBookings = bookings == null ? List.of() : List.copyOf(bookings);
        this.selectedRowIndex = null;
        clearEmbeddedFlow();
        hideCancellationPreview();
        rebuildRows();
        refreshPostSearchVisibility();
    }

    public void showCancellationPreview(double refundAmount, int refundPercentage) {
        refundLabel.setText("Refund after cancellation (" + refundPercentage + "%): ₹" + String.format("%.2f", refundAmount));
        cancellationSection.setManaged(true);
        cancellationSection.setVisible(true);
    }

    public void hideCancellationPreview() {
        refundLabel.setText("");
        cancellationSection.setManaged(false);
        cancellationSection.setVisible(false);
    }

    public void showEmbeddedFlow(Parent content) {
        if (content instanceof Node node) {
            detachFromCurrentParent(node);
            embeddedFlowSection.getChildren().setAll(embeddedFlowTitle, node);
            embeddedFlowSection.setManaged(true);
            embeddedFlowSection.setVisible(true);
        }
    }

    public void clearEmbeddedFlow() {
        embeddedFlowSection.getChildren().clear();
        embeddedFlowSection.setManaged(false);
        embeddedFlowSection.setVisible(false);
    }

    private void detachFromCurrentParent(Node node) {
        if (node.getParent() instanceof Pane pane) {
            pane.getChildren().remove(node);
            return;
        }
        if (node.getParent() instanceof ScrollPane scrollPane) {
            scrollPane.setContent(null);
        }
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
        selectedRowIndex = null;
        hasSearched = false;
        clearEmbeddedFlow();
        hideCancellationPreview();
        statusLabel.setText("");
        rebuildRows();
        refreshPostSearchVisibility();
    }
}
