package com.osdl.hotel.view;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

import com.osdl.hotel.model.BookingSearchInput;
import com.osdl.hotel.model.RoomType;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class MakeBookingView {

    private final VBox root;
    private final DatePicker checkInDatePicker;
    private final DatePicker checkOutDatePicker;
    private final TextField adultsField;
    private final Button searchButton;
    private final Button bookButton;
    private final VBox resultsContainer;
    private final ScrollPane resultScrollPane;
    private final VBox resultsSection;
    private final Label statusLabel;
    private List<RoomType> currentRoomTypes;    private final java.util.Map<String, ComboBox<Integer>> roomQuantityMap;
    private Consumer<BookingSearchInput> searchHandler;
    private Runnable bookHandler;

    public MakeBookingView() {
        this.root = new VBox(14);
        this.checkInDatePicker = new DatePicker();
        this.checkOutDatePicker = new DatePicker();
        this.adultsField = new TextField();
        this.searchButton = new Button("Search Available Rooms");
        this.bookButton = new Button("Book");
        this.resultsContainer = new VBox(8);
        this.resultScrollPane = new ScrollPane(resultsContainer);
        this.resultsSection = new VBox(12);
        this.statusLabel = new Label();
        this.currentRoomTypes = new java.util.ArrayList<>();
        this.roomQuantityMap = new java.util.HashMap<>();

        configureLayout();
    }

    private void configureLayout() {
        root.setPadding(new Insets(6, 0, 0, 0));

        checkInDatePicker.setPromptText("Check In Date");
        checkOutDatePicker.setPromptText("Check Out Date");
        adultsField.setPromptText("Number of Adults");
        adultsField.setTextFormatter(new TextFormatter<>(change -> {
            if (change.getControlNewText().matches("\\d*")) {
                return change;
            }
            return null;
        }));

        configureDateCellRules();
        bindLiveValidation();

        HBox formRow = new HBox(12,
                labeledField("Check In Date", checkInDatePicker),
                labeledField("Check Out Date", checkOutDatePicker),
                labeledField("Number of Adults", adultsField));
        formRow.setAlignment(Pos.BOTTOM_LEFT);

        searchButton.setStyle("-fx-background-color: #0F766E; -fx-text-fill: white; -fx-font-weight: bold;");
        searchButton.setDisable(true);
        searchButton.setOnAction(event -> {
            roomQuantityMap.clear();
            if (searchHandler != null) {
                searchHandler.accept(new BookingSearchInput(
                        checkInDatePicker.getValue(),
                        checkOutDatePicker.getValue(),
                        adultsField.getText()));
            }
        });

        Label resultsTitle = new Label("Available Room Types");
        resultsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        resultScrollPane.setFitToWidth(true);
        resultScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        resultScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        resultScrollPane.setPrefHeight(520);
        resultScrollPane.setStyle("-fx-background: #F8FAFC; -fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1;");

        resultsSection.getChildren().addAll(resultsTitle, resultScrollPane, bookButton);
        resultsSection.setVisible(false);

        bookButton.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;");
        bookButton.setOnAction(event -> {
            if (bookHandler != null) {
                bookHandler.run();
            }
        });

        statusLabel.setWrapText(true);

        root.getChildren().addAll(formRow, searchButton, resultsSection, statusLabel);
        VBox.setVgrow(resultScrollPane, Priority.ALWAYS);

        clearResults();
        validateInputsAndUpdateState();
    }

    private void configureDateCellRules() {
        checkInDatePicker.setDayCellFactory(datePicker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    return;
                }

                boolean invalid = item.isBefore(LocalDate.now());
                setDisable(invalid);
                if (invalid) {
                    setStyle("-fx-background-color: #E5E7EB; -fx-text-fill: #9CA3AF;");
                }
            }
        });

        checkOutDatePicker.setDayCellFactory(datePicker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    return;
                }

                LocalDate checkInDate = checkInDatePicker.getValue();
                boolean invalid;
                if (checkInDate == null) {
                    invalid = !item.isAfter(LocalDate.now());
                } else {
                    invalid = !item.isAfter(checkInDate) || item.isAfter(checkInDate.plusDays(30));
                }

                setDisable(invalid);
                if (invalid) {
                    setStyle("-fx-background-color: #E5E7EB; -fx-text-fill: #9CA3AF;");
                }
            }
        });
    }

    private void bindLiveValidation() {
        checkInDatePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            LocalDate checkOutDate = checkOutDatePicker.getValue();
            if (newValue != null && checkOutDate != null) {
                if (!checkOutDate.isAfter(newValue) || checkOutDate.isAfter(newValue.plusDays(30))) {
                    checkOutDatePicker.setValue(null);
                }
            }
            validateInputsAndUpdateState();
        });

        checkOutDatePicker.valueProperty().addListener((observable, oldValue, newValue) ->
                validateInputsAndUpdateState());

        adultsField.textProperty().addListener((observable, oldValue, newValue) ->
                validateInputsAndUpdateState());
    }

    private void validateInputsAndUpdateState() {
        String error = validateInputs();
        searchButton.setDisable(error != null);
        if (error == null) {
            showSuccess("All inputs are valid. Click Search Available Rooms.");
        } else {
            showError(error);
        }
    }

    private String validateInputs() {
        LocalDate checkInDate = checkInDatePicker.getValue();
        LocalDate checkOutDate = checkOutDatePicker.getValue();

        if (checkInDate == null) {
            return "Check in date is required and must be today or later.";
        }
        if (checkInDate.isBefore(LocalDate.now())) {
            return "Check in date should be today or later.";
        }

        if (checkOutDate == null) {
            return "Check out date is required.";
        }
        if (!checkOutDate.isAfter(checkInDate)) {
            return "Check out date should be after check in date.";
        }
        if (checkOutDate.isAfter(checkInDate.plusDays(30))) {
            return "Check out date can be at most 30 days after check in date.";
        }

        String adultsInput = adultsField.getText();
        if (adultsInput == null || adultsInput.isBlank()) {
            return "Number of adults is required.";
        }

        int adults;
        try {
            adults = Integer.parseInt(adultsInput);
        } catch (NumberFormatException exception) {
            return "Number of adults must be a valid integer.";
        }

        if (adults <= 0) {
            return "Number of adults should be greater than 0.";
        }

        return null;
    }

    private VBox labeledField(String labelText, javafx.scene.Node field) {
        Label label = new Label(labelText);
        VBox container = new VBox(6, label, field);
        container.setPrefWidth(220);
        return container;
    }

    public Parent getRoot() {
        return root;
    }

    public void setSearchHandler(Consumer<BookingSearchInput> searchHandler) {
        this.searchHandler = searchHandler;
    }

    public void setBookHandler(Runnable bookHandler) {
        this.bookHandler = bookHandler;
    }

    public void showAvailableRooms(List<RoomType> roomTypes) {
        this.currentRoomTypes = new java.util.ArrayList<>(roomTypes);
        resultsContainer.getChildren().clear();
        resultsContainer.setSpacing(0);

        if (roomTypes.isEmpty()) {
            Label noData = new Label("No available room types found for the selected criteria.");
            noData.setStyle("-fx-text-fill: #374151; -fx-font-size: 14px;");
            noData.setPadding(new Insets(12));
            resultsContainer.getChildren().add(noData);
            resultsSection.setVisible(true);
            return;
        }

        resultsContainer.getChildren().add(buildResultsHeader());

        for (int i = 0; i < roomTypes.size(); i++) {
            resultsContainer.getChildren().add(buildResultRow(i, roomTypes.get(i)));
        }
        
        resultsSection.setVisible(true);
    }

    private GridPane buildResultsHeader() {
        GridPane header = new GridPane();
        header.setPadding(new Insets(10, 12, 10, 12));
        header.setHgap(12);
        header.setStyle("-fx-background-color: #E5E7EB; -fx-border-color: #CBD5E1;");

        header.add(headerLabel("Room Type"), 0, 0);
        header.add(headerLabel("Description"), 1, 0);
        header.add(headerLabel("Adults"), 2, 0);
        header.add(headerLabel("Price"), 3, 0);
        header.add(headerLabel("Total Quantity"), 4, 0);
        header.add(headerLabel("Quantity"), 5, 0);

        header.getColumnConstraints().addAll(
                columnConstraint(16),
                columnConstraint(35),
                columnConstraint(10),
                columnConstraint(11),
                columnConstraint(14),
                columnConstraint(14)
        );

        return header;
    }

    private GridPane buildResultRow(int rowIndex, RoomType roomType) {
        GridPane row = new GridPane();
        row.setPadding(new Insets(10, 12, 10, 12));
        row.setHgap(12);
        row.setStyle(rowIndex % 2 == 0
                ? "-fx-background-color: #FFFFFF; -fx-border-color: #E5E7EB;"
                : "-fx-background-color: #F1F5F9; -fx-border-color: #E5E7EB;");

        Label roomTypeLabel = dataLabel(roomType.getTypeName());

        Label descriptionLabel = dataLabel(roomType.getDescription());
        descriptionLabel.setWrapText(true);
        descriptionLabel.setMaxWidth(Double.MAX_VALUE);

        Label adultsLabel = dataLabel(adultsSymbols(roomType.getNumberOfAdults()));
        adultsLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        Label priceLabel = dataLabel(String.valueOf(roomType.getPrice()));
        Label totalQuantityLabel = dataLabel(String.valueOf(roomType.getTotalQuantity()));

        ComboBox<Integer> quantityDropdown = new ComboBox<>();
        quantityDropdown.setItems(FXCollections.observableArrayList(createQuantityRange(roomType.getTotalQuantity())));
        quantityDropdown.setValue(0);
        quantityDropdown.setPrefWidth(90);
        roomQuantityMap.put(roomType.getTypeName(), quantityDropdown);

        row.add(roomTypeLabel, 0, 0);
        row.add(descriptionLabel, 1, 0);
        row.add(adultsLabel, 2, 0);
        row.add(priceLabel, 3, 0);
        row.add(totalQuantityLabel, 4, 0);
        row.add(quantityDropdown, 5, 0);

        row.getColumnConstraints().addAll(
                columnConstraint(16),
                columnConstraint(35),
                columnConstraint(10),
                columnConstraint(11),
                columnConstraint(14),
                columnConstraint(14)
        );

        return row;
    }

    private List<Integer> createQuantityRange(int totalQuantity) {
        java.util.ArrayList<Integer> quantities = new java.util.ArrayList<>();
        for (int quantity = 0; quantity <= totalQuantity; quantity++) {
            quantities.add(quantity);
        }
        return quantities;
    }

    private ColumnConstraints columnConstraint(double widthPercent) {
        ColumnConstraints constraints = new ColumnConstraints();
        constraints.setPercentWidth(widthPercent);
        constraints.setFillWidth(true);
        constraints.setHgrow(Priority.SOMETIMES);
        return constraints;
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

    private String adultsSymbols(int adultsCount) {
        if (adultsCount <= 0) {
            return "";
        }
        return "👤".repeat(adultsCount);
    }

    public void clearResults() {
        resultsContainer.getChildren().clear();
        resultsSection.setVisible(false);
        this.currentRoomTypes.clear();
        this.roomQuantityMap.clear();
        Label hint = new Label("Enter booking details and click Search Available Rooms.");
        hint.setStyle("-fx-text-fill: #6B7280;");
        hint.setPadding(new Insets(12));
        resultsContainer.getChildren().add(hint);
    }

    public void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: #B91C1C;");
        statusLabel.setText(message);
    }

    public void showSuccess(String message) {
        statusLabel.setStyle("-fx-text-fill: #166534;");
        statusLabel.setText(message);
    }

    public LocalDate getCheckInDate() {
        return checkInDatePicker.getValue();
    }

    public LocalDate getCheckOutDate() {
        return checkOutDatePicker.getValue();
    }

    public int getSelectedRoomCapacity() {
        int totalCapacity = 0;
        
        for (javafx.scene.Node node : resultsContainer.getChildren()) {
            if (node instanceof GridPane row) {
                if (row.getChildren().size() >= 6) {
                    javafx.scene.Node quantityNode = row.getChildren().get(5);
                    if (quantityNode instanceof ComboBox<?> quantityDropdown) {
                        Object selectedValue = quantityDropdown.getValue();
                        Integer selectedQuantity = selectedValue instanceof Integer value ? value : null;
                        if (selectedQuantity != null && selectedQuantity > 0) {
                            for (RoomType room : currentRoomTypes) {
                                if (row.getChildren().get(0) instanceof Label roomTypeLabel) {
                                    if (room.getTypeName().equals(roomTypeLabel.getText())) {
                                        totalCapacity += selectedQuantity * room.getNumberOfAdults();
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        return totalCapacity;
    }

    public int getNumberOfAdults() {
        String adultsInput = adultsField.getText();
        if (adultsInput == null || adultsInput.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(adultsInput);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public com.osdl.hotel.model.BookingItems getBookingItems() {
        com.osdl.hotel.model.BookingItems bookingItems = new com.osdl.hotel.model.BookingItems(getNumberOfAdults());
        
        for (RoomType roomType : currentRoomTypes) {
            ComboBox<Integer> quantityDropdown = roomQuantityMap.get(roomType.getTypeName());
            if (quantityDropdown != null && quantityDropdown.getValue() != null && quantityDropdown.getValue() > 0) {
                int selectedQuantity = quantityDropdown.getValue();
                bookingItems.addItem(
                        roomType,
                        selectedQuantity,
                        getCheckInDate(),
                        getCheckOutDate()
                );
            }
        }
        return bookingItems;
    }

    public void resetForScreenEntry() {
        checkInDatePicker.setValue(null);
        checkOutDatePicker.setValue(null);
        adultsField.clear();
        statusLabel.setText("");
        clearResults();
        validateInputsAndUpdateState();
    }
}
