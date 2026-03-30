package com.osdl.hotel.controller;

import com.osdl.hotel.model.CheckOutPreview;
import com.osdl.hotel.service.CheckOutService;
import com.osdl.hotel.view.CheckOutView;
import com.osdl.hotel.view.MainLayoutView;

public class CheckOutController {

    private final CheckOutService checkOutService;
    private final MainLayoutView mainLayoutView;
    private final CheckOutView checkOutView;
    private Integer pendingRoomNumber;

    public CheckOutController(CheckOutService checkOutService, MainLayoutView mainLayoutView, CheckOutView checkOutView) {
        this.checkOutService = checkOutService;
        this.mainLayoutView = mainLayoutView;
        this.checkOutView = checkOutView;

        wireHandlers();
    }

    private void wireHandlers() {
        checkOutView.setShowBillHandler(this::showFinalBill);
        checkOutView.setConfirmCheckOutHandler(this::confirmCheckOut);
    }

    public void showCheckOutScreen() {
        pendingRoomNumber = null;
        checkOutView.hidePreview();
        checkOutView.showSuccess("Enter occupied room number and fetch final bill.");
        mainLayoutView.showScreen("Check Out", checkOutView.getRoot());
    }

    private void showFinalBill(int roomNumber) {
        try {
            CheckOutPreview preview = checkOutService.getCheckOutPreview(roomNumber);
            pendingRoomNumber = roomNumber;
            checkOutView.showCheckOutPreview(preview);
            checkOutView.showSuccess("Review bill and confirm check-out.");
        } catch (RuntimeException exception) {
            pendingRoomNumber = null;
            checkOutView.hidePreview();
            checkOutView.showError("Cannot proceed to check-out: " + exception.getMessage());
        }
    }

    private void confirmCheckOut(int roomNumberFromInput) {
        if (pendingRoomNumber == null || pendingRoomNumber != roomNumberFromInput) {
            checkOutView.showError("Click Show Final Bill for this room before confirming check-out.");
            return;
        }

        try {
            checkOutService.confirmCheckOut(roomNumberFromInput);
            pendingRoomNumber = null;
            checkOutView.hidePreview();
            checkOutView.clearRoomNumber();
            checkOutView.showSuccess("Check-out completed. Room marked unoccupied.");
        } catch (RuntimeException exception) {
            checkOutView.showError("Failed to complete check-out: " + exception.getMessage());
        }
    }
}
