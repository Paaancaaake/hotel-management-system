package com.osdl.hotel.controller;

import com.osdl.hotel.model.RoomType;
import com.osdl.hotel.model.RoomTypeFormInput;
import com.osdl.hotel.service.InventoryService;
import com.osdl.hotel.view.MainLayoutView;
import com.osdl.hotel.view.ManageInventoryView;
import javafx.collections.FXCollections;
import java.util.List;

public class InventoryController {

    private final InventoryService inventoryService;
    private final MainLayoutView mainLayoutView;
    private final ManageInventoryView manageInventoryView;

    public InventoryController(
            InventoryService inventoryService,
            MainLayoutView mainLayoutView,
            ManageInventoryView manageInventoryView
    ) {
        this.inventoryService = inventoryService;
        this.mainLayoutView = mainLayoutView;
        this.manageInventoryView = manageInventoryView;

        wireHandlers();
    }

    private void wireHandlers() {
        manageInventoryView.setShowAllHandler(this::loadRoomTypes);
        manageInventoryView.setCreateHandler(() -> {
            manageInventoryView.clearCreateForm();
            manageInventoryView.showSuccess("Enter details and click Save.");
        });
        manageInventoryView.setSaveCreateHandler(this::createRoomType);
        manageInventoryView.setSaveEditHandler(this::updateRoomTypeFromForm);
        manageInventoryView.setDeleteSelectedHandler(this::deleteSelectedRoomType);
    }

    public void showManageInventoryScreen() {
        mainLayoutView.showScreen("Manage Inventory", manageInventoryView.getRoot());
        manageInventoryView.showTableSection();
        loadRoomTypes();
    }

    private void loadRoomTypes() {
        try {
            List<RoomType> roomTypes = inventoryService.getAllRoomTypes();
            manageInventoryView.setRoomTypeItems(FXCollections.observableArrayList(roomTypes));
            manageInventoryView.showSuccess("Loaded " + roomTypes.size() + " room type records.");
        } catch (RuntimeException exception) {
            manageInventoryView.showError("Failed to load room types: " + exception.getMessage());
        }
    }

    private void createRoomType(RoomTypeFormInput input) {
        try {
            RoomType roomType = new RoomType(
                    required(input.getTypeName(), "Type Name"),
                    required(input.getDescription(), "Description"),
                    parseInt(input.getNumberOfAdults(), "Number of Adults"),
                    parseDouble(input.getPrice(), "Price"),
                    parseInt(input.getTotalQuantity(), "Total Quantity")
            );

            inventoryService.createRoomType(roomType);
            manageInventoryView.clearCreateForm();
            manageInventoryView.showSuccess("Room type created successfully.");
        } catch (IllegalArgumentException exception) {
            manageInventoryView.showError(exception.getMessage());
        } catch (RuntimeException exception) {
            manageInventoryView.showError("Failed to save room type: " + exception.getMessage());
        }
    }

    private void updateRoomTypeFromForm(int rowIndex, RoomTypeFormInput input) {
        try {
            RoomType updatedRoomType = new RoomType(
                    required(input.getTypeName(), "Type Name"),
                    required(input.getDescription(), "Description"),
                    parseInt(input.getNumberOfAdults(), "Number of Adults"),
                    parseDouble(input.getPrice(), "Price"),
                    parseInt(input.getTotalQuantity(), "Total Quantity")
            );

            inventoryService.updateRoomType(rowIndex, updatedRoomType);
            manageInventoryView.showTableSection();
            loadRoomTypes();
            manageInventoryView.showSuccess("Room type updated successfully.");
        } catch (IllegalArgumentException exception) {
            manageInventoryView.showError(exception.getMessage());
            loadRoomTypes();
        } catch (RuntimeException exception) {
            manageInventoryView.showError("Failed to update room type: " + exception.getMessage());
            loadRoomTypes();
        }
    }

    private void deleteSelectedRoomType(int rowIndex) {
        try {
            inventoryService.deleteRoomType(rowIndex);
            loadRoomTypes();
            manageInventoryView.showSuccess("Room type deleted successfully.");
        } catch (IllegalArgumentException exception) {
            manageInventoryView.showError(exception.getMessage());
            loadRoomTypes();
        } catch (RuntimeException exception) {
            manageInventoryView.showError("Failed to delete room type: " + exception.getMessage());
            loadRoomTypes();
        }
    }

    private String required(String value, String fieldName) {
        if (value == null || value.trim().isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    private int parseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(required(value, fieldName));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " must be a valid integer.");
        }
    }

    private double parseDouble(String value, String fieldName) {
        try {
            return Double.parseDouble(required(value, fieldName));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " must be a valid number.");
        }
    }
}
