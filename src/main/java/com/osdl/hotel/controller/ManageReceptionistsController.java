package com.osdl.hotel.controller;

import com.osdl.hotel.service.AuthService;
import com.osdl.hotel.view.MainLayoutView;
import com.osdl.hotel.view.ManageReceptionistsView;

public class ManageReceptionistsController {

    private final AuthService authService;
    private final MainLayoutView mainLayoutView;
    private final ManageReceptionistsView manageReceptionistsView;

    public ManageReceptionistsController(
        AuthService authService,
        MainLayoutView mainLayoutView,
        ManageReceptionistsView manageReceptionistsView
    ) {
        this.authService = authService;
        this.mainLayoutView = mainLayoutView;
        this.manageReceptionistsView = manageReceptionistsView;

        this.manageReceptionistsView.setAddHandler(this::onAddReceptionist);
        this.manageReceptionistsView.setRemoveHandler(this::onRemoveReceptionist);
    }

    public void showManageReceptionistsScreen() {
        refreshReceptionists();
        manageReceptionistsView.showEmployeesSection();
        mainLayoutView.showScreen("Manage Employees", manageReceptionistsView.getRoot());
    }

    private void onAddReceptionist(String username, String password) {
        try {
            authService.addReceptionist(username, password);
            manageReceptionistsView.clearForm();
            refreshReceptionists();
            manageReceptionistsView.showEmployeesSection();
            manageReceptionistsView.showSuccess("Employee added successfully.");
        } catch (IllegalArgumentException ex) {
            manageReceptionistsView.showError(ex.getMessage());
        }
    }

    private void onRemoveReceptionist(String username) {
        try {
            authService.removeReceptionist(username);
            refreshReceptionists();
            manageReceptionistsView.showEmployeesSection();
            manageReceptionistsView.showSuccess("Employee removed successfully.");
        } catch (IllegalArgumentException ex) {
            manageReceptionistsView.showError(ex.getMessage());
        }
    }

    private void refreshReceptionists() {
        manageReceptionistsView.setReceptionists(authService.getReceptionists());
    }
}
