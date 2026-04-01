package com.osdl.hotel.view;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.osdl.hotel.model.RoomType;
import com.osdl.hotel.model.RoomTypeFormInput;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class ManageInventoryView {

    private final VBox root;
    private final Button showAllButton;
    private final Button createNewButton;
    private final VBox tableSection;
    private final VBox roomTypeFormSection;
    private final VBox rowsContainer;
    private final ScrollPane rowsScrollPane;
    private final Label statusLabel;
    private final Label formTitleLabel;
    private final Button saveButton;
    private final Button editSelectedButton;
    private final Button deleteSelectedButton;
    private final Label emptyStateLabel;
    private ObservableList<RoomType> currentRoomTypes;

    private final TextField typeNameField;
    private final TextField descriptionField;
    private final TextField adultsField;
    private final TextField priceField;
    private final TextField totalQuantityField;

    private Runnable showAllHandler;
    private Runnable createHandler;
    private Consumer<RoomTypeFormInput> saveCreateHandler;
    private BiConsumer<Integer, RoomTypeFormInput> saveEditHandler;
    private Consumer<Integer> deleteSelectedHandler;

    private FormMode currentFormMode;
    private Integer editingRowIndex;
    private Integer selectedRowIndex;

    public ManageInventoryView() {
        this.root = new VBox(16);
        this.showAllButton = new Button("Show All Room Types");
        this.createNewButton = new Button("Create New Room Type");
        this.tableSection = new VBox(10);
        this.rowsContainer = new VBox(0);
        this.rowsScrollPane = new ScrollPane(rowsContainer);
        this.roomTypeFormSection = new VBox(10);
        this.statusLabel = new Label();
        this.formTitleLabel = new Label();
        this.saveButton = new Button("Save");
        this.editSelectedButton = new Button("Edit Selected Room Type");
        this.deleteSelectedButton = new Button("Delete Selected Room Type");
        this.emptyStateLabel = new Label("No room types found. Click Create New Room Type to add one.");

        this.typeNameField = new TextField();
        this.descriptionField = new TextField();
        this.adultsField = new TextField();
        this.priceField = new TextField();
        this.totalQuantityField = new TextField();
        this.currentFormMode = FormMode.CREATE;
        this.editingRowIndex = null;
        this.selectedRowIndex = null;

        configureLayout();
    }

    private void configureLayout() {
        root.setPadding(new Insets(10, 0, 0, 0));
        root.setMinHeight(760);
        root.setPrefHeight(760);
        root.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (!(event.getTarget() instanceof Node targetNode)) {
                clearSelectedRow();
                return;
            }
            if (!isInsideDataRow(targetNode) && !isInsideSelectionControl(targetNode)) {
                clearSelectedRow();
            }
        });

        HBox actions = new HBox(12, showAllButton, createNewButton);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(actions, new Insets(10, 0, 0, 0));

        showAllButton.setStyle("-fx-background-color: #0F766E; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 14 10 14;");
        createNewButton.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 14 10 14;");

        showAllButton.setOnAction(event -> {
            showTableSection();
            if (showAllHandler != null) {
                showAllHandler.run();
            }
        });

        createNewButton.setOnAction(event -> {
            openCreateForm();
            if (createHandler != null) {
                createHandler.run();
            }
        });

        configureShowAllArea();
        tableSection.setPadding(new Insets(12));
        tableSection.setMinHeight(560);
        tableSection.setPrefHeight(560);
        VBox.setMargin(tableSection, new Insets(10, 0, 0, 0));
        tableSection.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-border-radius: 10; -fx-border-color: #D1D5DB;");

        HBox tableActions = new HBox(10);
        tableActions.setAlignment(Pos.CENTER_LEFT);
        editSelectedButton.setOnAction(event -> {
            if (selectedRowIndex == null || currentRoomTypes == null || selectedRowIndex < 0 || selectedRowIndex >= currentRoomTypes.size()) {
                showError("Select a room type row and then click Edit Selected Room Type.");
                return;
            }
            RoomType selected = currentRoomTypes.get(selectedRowIndex);
            openEditForm(selectedRowIndex, selected);
        });

        deleteSelectedButton.setStyle("-fx-background-color: #DC2626; -fx-text-fill: white; -fx-font-weight: bold;");
        deleteSelectedButton.setOnAction(event -> {
            if (selectedRowIndex == null || currentRoomTypes == null || selectedRowIndex < 0 || selectedRowIndex >= currentRoomTypes.size()) {
                showError("Select a room type row and then click Delete Selected Room Type.");
                return;
            }
            if (deleteSelectedHandler != null) {
                deleteSelectedHandler.accept(selectedRowIndex);
            }
        });

        tableActions.getChildren().addAll(editSelectedButton, deleteSelectedButton);

        tableSection.getChildren().addAll(rowsScrollPane, tableActions);
        VBox.setVgrow(rowsScrollPane, Priority.ALWAYS);

        configureCreateRoomTypeForm();

        statusLabel.setWrapText(true);

        root.getChildren().addAll(actions, tableSection, roomTypeFormSection, statusLabel);
        showTableSection();
    }

    private void configureShowAllArea() {
        rowsContainer.setStyle("-fx-background-color: #F8FAFC;");
        rowsContainer.setFillWidth(true);
        rowsContainer.setMinHeight(Region.USE_PREF_SIZE);
        rowsContainer.setPrefHeight(Region.USE_COMPUTED_SIZE);
        rowsContainer.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (!isInsideDataRow((Node) event.getTarget())) {
                clearSelectedRow();
            }
        });

        rowsScrollPane.setFitToWidth(true);
        rowsScrollPane.setFitToHeight(true);
        rowsScrollPane.setPannable(true);
        rowsScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        rowsScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        rowsScrollPane.setStyle("-fx-background: #F8FAFC; -fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1; -fx-border-radius: 8; -fx-background-radius: 8;");

        rowsContainer.getChildren().add(buildHeaderRow());

        emptyStateLabel.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 15px;");
        emptyStateLabel.setPadding(new Insets(12));
        rowsContainer.getChildren().add(emptyStateLabel);
    }

    private GridPane buildHeaderRow() {
        GridPane header = new GridPane();
        header.setPadding(new Insets(10, 12, 10, 12));
        header.setHgap(12);
        header.setStyle("-fx-background-color: #E5E7EB; -fx-border-color: #CBD5E1;");

        header.add(headerLabel("Room Type"), 0, 0);
        header.add(headerLabel("Description"), 1, 0);
        header.add(headerLabel("Number of Adults"), 2, 0);
        header.add(headerLabel("Price"), 3, 0);
        header.add(headerLabel("Total Quantity"), 4, 0);

        header.getColumnConstraints().addAll(
            columnConstraint(18),
            columnConstraint(42),
                columnConstraint(15),
            columnConstraint(12),
            columnConstraint(13)
        );

        return header;
    }

    private javafx.scene.layout.ColumnConstraints columnConstraint(double widthPercent) {
        javafx.scene.layout.ColumnConstraints constraints = new javafx.scene.layout.ColumnConstraints();
        constraints.setPercentWidth(widthPercent);
        constraints.setFillWidth(true);
        constraints.setHgrow(Priority.SOMETIMES);
        return constraints;
    }

    private Label headerLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        return label;
    }

    private void rebuildRows() {
        rowsContainer.getChildren().setAll(buildHeaderRow());

        if (currentRoomTypes == null || currentRoomTypes.isEmpty()) {
            rowsContainer.getChildren().add(emptyStateLabel);
            selectedRowIndex = null;
            return;
        }

        for (int i = 0; i < currentRoomTypes.size(); i++) {
            RoomType roomType = currentRoomTypes.get(i);
            rowsContainer.getChildren().add(buildDataRow(i, roomType));
        }
    }

    private GridPane buildDataRow(int index, RoomType roomType) {
        GridPane row = new GridPane();
        row.setPadding(new Insets(10, 12, 10, 12));
        row.setHgap(12);
        row.setStyle(rowStyle(index, index == safeSelectedRowIndex()));
        row.setUserData("DATA_ROW");

        Label roomTypeLabel = dataLabel(roomType.getTypeName());

        Label descriptionLabel = dataLabel(roomType.getDescription());
        descriptionLabel.setWrapText(true);
        descriptionLabel.setMaxWidth(Double.MAX_VALUE);
        descriptionLabel.setMinWidth(0);

        Label adultsLabel = dataLabel(adultsSymbols(roomType.getNumberOfAdults()));
        adultsLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        Label priceLabel = dataLabel(String.valueOf(roomType.getPrice()));
        Label totalQuantityLabel = dataLabel(String.valueOf(roomType.getTotalQuantity()));

        row.add(roomTypeLabel, 0, 0);
        row.add(descriptionLabel, 1, 0);
        row.add(adultsLabel, 2, 0);
        row.add(priceLabel, 3, 0);
        row.add(totalQuantityLabel, 4, 0);

        row.getColumnConstraints().addAll(
            columnConstraint(18),
            columnConstraint(42),
                columnConstraint(15),
            columnConstraint(12),
            columnConstraint(13)
        );

        row.setOnMouseClicked(event -> {
            selectedRowIndex = index;
            rebuildRows();
            event.consume();
        });

        return row;
    }

    private String adultsSymbols(int adultsCount) {
        if (adultsCount <= 0) {
            return "";
        }
        return "👤".repeat(adultsCount);
    }

    private Label dataLabel(String text) {
        Label label = new Label(text == null ? "" : text);
        label.setStyle("-fx-font-size: 15px; -fx-text-fill: #111827;");
        return label;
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

    private int safeSelectedRowIndex() {
        Integer index = selectedRowIndex;
        if (index == null) {
            return -1;
        }
        return index;
    }

    private boolean isInsideDataRow(Node node) {
        Node current = node;
        while (current != null) {
            if ("DATA_ROW".equals(current.getUserData())) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    private boolean isInsideSelectionControl(Node node) {
        Node current = node;
        while (current != null) {
            if (current == editSelectedButton || current == deleteSelectedButton || current == rowsScrollPane) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    private void clearSelectedRow() {
        if (selectedRowIndex != null) {
            selectedRowIndex = null;
            rebuildRows();
        }
    }

    private void configureCreateRoomTypeForm() {
        formTitleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        typeNameField.setPromptText("Type Name");
        descriptionField.setPromptText("Description");
        adultsField.setPromptText("Number of Adults");
        priceField.setPromptText("Price");
        totalQuantityField.setPromptText("Total Quantity");

        VBox fields = new VBox(10,
                labeledField("Type Name", typeNameField),
                labeledField("Description", descriptionField),
                labeledField("Number of Adults", adultsField),
                labeledField("Price", priceField),
                labeledField("Total Quantity", totalQuantityField));

        saveButton.setOnAction(event -> {
            RoomTypeFormInput input = new RoomTypeFormInput(
                    typeNameField.getText(),
                    descriptionField.getText(),
                    adultsField.getText(),
                    priceField.getText(),
                    totalQuantityField.getText());

            if (currentFormMode == FormMode.CREATE) {
                if (saveCreateHandler != null) {
                    saveCreateHandler.accept(input);
                }
                return;
            }

            if (editingRowIndex == null) {
                showError("No row selected for edit.");
                return;
            }
            if (saveEditHandler != null) {
                saveEditHandler.accept(editingRowIndex, input);
            }
        });

        roomTypeFormSection.getChildren().addAll(formTitleLabel, fields, saveButton);
    }

    private VBox labeledField(String labelText, TextField field) {
        Label label = new Label(labelText);
        VBox fieldBox = new VBox(6, label, field);
        fieldBox.setAlignment(Pos.TOP_LEFT);
        return fieldBox;
    }

    private void openCreateForm() {
        currentFormMode = FormMode.CREATE;
        editingRowIndex = null;
        formTitleLabel.setText("Create New Room Type");
        saveButton.setText("Save");
        clearFormFields();
        showCreateSection();
    }

    private void openEditForm(int rowIndex, RoomType roomType) {
        currentFormMode = FormMode.EDIT;
        editingRowIndex = rowIndex;
        formTitleLabel.setText("Edit Room Type");
        saveButton.setText("Save Changes");
        typeNameField.setText(roomType.getTypeName());
        descriptionField.setText(roomType.getDescription());
        adultsField.setText(String.valueOf(roomType.getNumberOfAdults()));
        priceField.setText(String.valueOf(roomType.getPrice()));
        totalQuantityField.setText(String.valueOf(roomType.getTotalQuantity()));
        showCreateSection();
    }

    public Parent getRoot() {
        return root;
    }

    public void setShowAllHandler(Runnable showAllHandler) {
        this.showAllHandler = showAllHandler;
    }

    public void setCreateHandler(Runnable createHandler) {
        this.createHandler = createHandler;
    }

    public void setSaveCreateHandler(Consumer<RoomTypeFormInput> saveCreateHandler) {
        this.saveCreateHandler = saveCreateHandler;
    }

    public void setSaveEditHandler(BiConsumer<Integer, RoomTypeFormInput> saveEditHandler) {
        this.saveEditHandler = saveEditHandler;
    }

    public void setDeleteSelectedHandler(Consumer<Integer> deleteSelectedHandler) {
        this.deleteSelectedHandler = deleteSelectedHandler;
    }

    public void setRoomTypeItems(ObservableList<RoomType> roomTypes) {
        this.currentRoomTypes = roomTypes;
        if (selectedRowIndex != null && (roomTypes == null || selectedRowIndex >= roomTypes.size())) {
            selectedRowIndex = null;
        }
        rebuildRows();
    }

    public void clearCreateForm() {
        openCreateForm();
    }

    private void clearFormFields() {
        typeNameField.clear();
        descriptionField.clear();
        adultsField.clear();
        priceField.clear();
        totalQuantityField.clear();
    }

    public void showTableSection() {
        tableSection.setVisible(true);
        tableSection.setManaged(true);
        roomTypeFormSection.setVisible(false);
        roomTypeFormSection.setManaged(false);
    }

    public void showCreateSection() {
        roomTypeFormSection.setVisible(true);
        roomTypeFormSection.setManaged(true);
        tableSection.setVisible(false);
        tableSection.setManaged(false);
    }

    public void showSuccess(String message) {
        statusLabel.setStyle("-fx-text-fill: #166534;");
        statusLabel.setText(message);
    }

    public void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: #B91C1C;");
        statusLabel.setText(message);
    }

    public void resetForScreenEntry() {
        clearSelectedRow();
        currentFormMode = FormMode.CREATE;
        editingRowIndex = null;
        clearFormFields();
        statusLabel.setText("");
        showTableSection();
    }

    private enum FormMode {
        CREATE,
        EDIT
    }
}
