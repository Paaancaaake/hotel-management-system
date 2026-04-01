package com.osdl.hotel.view;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.osdl.hotel.model.UserAccount;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class ManageReceptionistsView {

    private final VBox root;
    private final HBox topActionRow;
    private final Button createNewEmployeeButton;
    private final Button showEmployeesButton;
    private final VBox employeesSection;
    private final VBox createEmployeeSection;
    private final TableView<UserAccount> receptionistTable;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final Label messageLabel;

    private BiConsumer<String, String> addHandler;
    private Consumer<String> removeHandler;

    public ManageReceptionistsView() {
        root = new VBox(12);
        root.setPadding(new Insets(8, 0, 0, 0));

        showEmployeesButton = new Button("Show Employees");
        showEmployeesButton.setStyle("-fx-background-color: #0F766E; -fx-text-fill: white; -fx-font-weight: bold;");

        createNewEmployeeButton = new Button("Create New Employee");
        createNewEmployeeButton.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;");

        topActionRow = new HBox(10, createNewEmployeeButton, showEmployeesButton);
        topActionRow.setAlignment(Pos.CENTER_LEFT);

        receptionistTable = new TableView<>();
        receptionistTable.setPrefHeight(260);
        receptionistTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        receptionistTable.setStyle("-fx-background-color: #F8FAFC;"
            + "-fx-border-color: #CBD5E1;"
            + "-fx-font-size: 16px;"
            + "-fx-selection-bar: #1D4ED8;"
            + "-fx-selection-bar-non-focused: #2563EB;");

        TableColumn<UserAccount, String> usernameColumn = new TableColumn<>("Username");
        usernameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().username()));
        usernameColumn.setCellFactory(column -> createEmployeeCell());

        TableColumn<UserAccount, String> passwordColumn = new TableColumn<>("Password");
        passwordColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().password()));
        passwordColumn.setCellFactory(column -> createEmployeeCell());

        receptionistTable.getColumns().add(usernameColumn);
        receptionistTable.getColumns().add(passwordColumn);
        receptionistTable.setRowFactory(tableView -> new javafx.scene.control.TableRow<>() {
            @Override
            protected void updateItem(UserAccount account, boolean empty) {
                super.updateItem(account, empty);

                if (empty || account == null) {
                    setStyle("");
                } else if (!isSelected() && getIndex() % 2 == 0) {
                    setStyle("-fx-background-color: #FFFFFF;");
                } else if (!isSelected()) {
                    setStyle("-fx-background-color: #EFF6FF;");
                } else {
                    setStyle("-fx-background-color: #1D4ED8;");
                }
            }
        });

        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1;");

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1;");

        Button addButton = new Button("Add Employee");
        addButton.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;");
        addButton.setOnAction(event -> onAddClicked());

        Button removeButton = new Button("Remove Selected");
        removeButton.setStyle("-fx-background-color: #DC2626; -fx-text-fill: white; -fx-font-weight: bold;");
        removeButton.setOnAction(event -> onRemoveClicked());

        HBox actionRow = new HBox(10, addButton, removeButton);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        messageLabel = new Label();
        messageLabel.setManaged(false);
        messageLabel.setVisible(false);

        VBox listCard = new VBox(8, receptionistTable, removeButton);
        listCard.setPadding(new Insets(12));
        listCard.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D1D5DB; -fx-background-radius: 10; -fx-border-radius: 10;");
        listCard.setMaxWidth(Region.USE_PREF_SIZE);
        listCard.prefWidthProperty().bind(root.widthProperty().multiply(0.2));
        listCard.minWidthProperty().bind(root.widthProperty().multiply(0.2));

        VBox formCard = new VBox(10,
            usernameField,
            passwordField,
            addButton
        );
        formCard.setPadding(new Insets(12));
        formCard.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D1D5DB; -fx-background-radius: 10; -fx-border-radius: 10;");

        employeesSection = new VBox(8, listCard);
        createEmployeeSection = new VBox(8, formCard);
        employeesSection.setVisible(true);
        employeesSection.setManaged(true);
        createEmployeeSection.setVisible(false);
        createEmployeeSection.setManaged(false);

        createNewEmployeeButton.setOnAction(event -> showCreateEmployeeSection());
        showEmployeesButton.setOnAction(event -> showEmployeesSection());

        VBox.setVgrow(receptionistTable, Priority.ALWAYS);

        root.getChildren().addAll(
            topActionRow,
            employeesSection,
            createEmployeeSection,
            messageLabel
        );
    }

    public Parent getRoot() {
        return root;
    }

    public void setAddHandler(BiConsumer<String, String> addHandler) {
        this.addHandler = addHandler;
    }

    public void setRemoveHandler(Consumer<String> removeHandler) {
        this.removeHandler = removeHandler;
    }

    public void setReceptionists(List<UserAccount> receptionists) {
        receptionistTable.setItems(FXCollections.observableArrayList(receptionists));
    }

    public void clearForm() {
        usernameField.clear();
        passwordField.clear();
    }

    public void showEmployeesSection() {
        employeesSection.setVisible(true);
        employeesSection.setManaged(true);
        createEmployeeSection.setVisible(false);
        createEmployeeSection.setManaged(false);
    }

    public void showCreateEmployeeSection() {
        employeesSection.setVisible(false);
        employeesSection.setManaged(false);
        createEmployeeSection.setVisible(true);
        createEmployeeSection.setManaged(true);
    }

    public void showSuccess(String message) {
        messageLabel.setStyle("-fx-text-fill: #166534;");
        messageLabel.setText(message);
        messageLabel.setManaged(true);
        messageLabel.setVisible(true);
    }

    public void showError(String message) {
        messageLabel.setStyle("-fx-text-fill: #B91C1C;");
        messageLabel.setText(message);
        messageLabel.setManaged(true);
        messageLabel.setVisible(true);
    }

    private void onAddClicked() {
        if (addHandler == null) {
            return;
        }
        addHandler.accept(usernameField.getText(), passwordField.getText());
    }

    private void onRemoveClicked() {
        if (removeHandler == null) {
            return;
        }

        UserAccount selected = receptionistTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            removeHandler.accept(selected.username());
            return;
        }

        showError("Select an employee account to remove.");
    }

    private TableCell<UserAccount, String> createEmployeeCell() {
        return new TableCell<>() {
            {
                selectedProperty().addListener((observable, oldSelected, newSelected) -> updateCellStyle());
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
                updateCellStyle();
            }

            private void updateCellStyle() {
                if (isEmpty() || getItem() == null) {
                    setStyle("");
                    return;
                }

                if (isSelected()) {
                    setStyle("-fx-background-color: #1D4ED8; -fx-text-fill: white; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-background-color: transparent; -fx-text-fill: #0F172A;");
                }
            }
        };
    }
}
