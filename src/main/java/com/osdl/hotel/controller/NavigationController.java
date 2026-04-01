package com.osdl.hotel.controller;

import com.osdl.hotel.model.SidebarOption;
import com.osdl.hotel.model.UserRole;
import com.osdl.hotel.service.NavigationService;
import com.osdl.hotel.view.MainLayoutView;

public class NavigationController {

    private final NavigationService navigationService;
    private final MainLayoutView mainLayoutView;
    private final DashboardController dashboardController;
    private final InventoryController inventoryController;
    private final MakeBookingController makeBookingController;
    private final ManageBookingController manageBookingController;
    private final CheckInController checkInController;
    private final CheckOutController checkOutController;
    private final ManageReceptionistsController manageReceptionistsController;
    private Runnable logoutHandler;
    private UserRole currentRole;

    public NavigationController(
            NavigationService navigationService,
            MainLayoutView mainLayoutView,
            DashboardController dashboardController,
            InventoryController inventoryController,
            MakeBookingController makeBookingController,
            ManageBookingController manageBookingController,
            CheckInController checkInController,
            CheckOutController checkOutController,
            ManageReceptionistsController manageReceptionistsController
    ) {
        this.navigationService = navigationService;
        this.mainLayoutView = mainLayoutView;
        this.dashboardController = dashboardController;
        this.inventoryController = inventoryController;
        this.makeBookingController = makeBookingController;
        this.manageBookingController = manageBookingController;
        this.checkInController = checkInController;
        this.checkOutController = checkOutController;
        this.manageReceptionistsController = manageReceptionistsController;
    }

    public void initializeDefaultView() {
        SidebarOption defaultOption = navigationService.getDefaultOption(currentRole);
        if (defaultOption != null) {
            onOptionSelected(defaultOption);
        }
    }

    public void setCurrentRole(UserRole currentRole) {
        this.currentRole = currentRole;
    }

    public void setLogoutHandler(Runnable logoutHandler) {
        this.logoutHandler = logoutHandler;
    }

    public void onOptionSelected(SidebarOption option) {
        if (!navigationService.canAccess(option, currentRole)) {
            mainLayoutView.showPlaceholderMessage(
                "Access Denied",
                "Your role does not have access to " + option.getDisplayName() + "."
            );
            return;
        }

        if ((option == SidebarOption.MANAGE_BOOKING
                || option == SidebarOption.CHECK_IN
                || option == SidebarOption.CHECK_OUT
                || option == SidebarOption.LOGOUT)
                && !makeBookingController.confirmCancelModificationIfNeeded()) {
            return;
        }

        if (option == SidebarOption.LOGOUT) {
            if (logoutHandler != null) {
                logoutHandler.run();
            }
            return;
        }

        mainLayoutView.markActiveOption(option);

        if (option == SidebarOption.DASHBOARD) {
            dashboardController.showDashboardScreen();
            return;
        }

        if (option == SidebarOption.MANAGE_INVENTORY) {
            inventoryController.showManageInventoryScreen();
            return;
        }

        if (option == SidebarOption.MAKE_BOOKING) {
            makeBookingController.showMakeBookingScreen();
            return;
        }

        if (option == SidebarOption.MANAGE_BOOKING) {
            manageBookingController.showManageBookingScreen();
            return;
        }

        if (option == SidebarOption.CHECK_IN) {
            checkInController.showCheckInScreen();
            return;
        }

        if (option == SidebarOption.CHECK_OUT) {
            checkOutController.showCheckOutScreen();
            return;
        }

        if (option == SidebarOption.MANAGE_RECEPTIONISTS) {
            manageReceptionistsController.showManageReceptionistsScreen();
            return;
        }

        String screenTitle = navigationService.getScreenTitle(option);
        mainLayoutView.showPlaceholderMessage(
                screenTitle,
                screenTitle + " module is ready for implementation."
        );
    }
}
