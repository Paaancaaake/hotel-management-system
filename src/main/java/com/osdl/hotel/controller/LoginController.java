package com.osdl.hotel.controller;

import com.osdl.hotel.model.UserAccount;
import com.osdl.hotel.model.UserRole;
import com.osdl.hotel.service.AuthService;
import com.osdl.hotel.service.NavigationService;
import com.osdl.hotel.view.LoginView;
import com.osdl.hotel.view.LoginView.LoginCredentials;
import com.osdl.hotel.view.MainLayoutView;

public class LoginController {

    private final AuthService authService;
    private final NavigationService navigationService;
    private final NavigationController navigationController;
    private final MainLayoutView mainLayoutView;
    private final LoginView loginView;

    public LoginController(
        AuthService authService,
        NavigationService navigationService,
        NavigationController navigationController,
        MainLayoutView mainLayoutView,
        LoginView loginView
    ) {
        this.authService = authService;
        this.navigationService = navigationService;
        this.navigationController = navigationController;
        this.mainLayoutView = mainLayoutView;
        this.loginView = loginView;

        this.loginView.setLoginHandler(this::onLoginRequested);
    }

    public void showLoginScreen() {
        navigationController.setCurrentRole(null);
        mainLayoutView.setSidebarVisible(false);
        mainLayoutView.setVisibleOptions(navigationService.getAccessibleOptions(null));
        loginView.reset();
        mainLayoutView.showImmersiveScreen(loginView.getRoot());
    }

    private void onLoginRequested(UserRole role, LoginCredentials credentials) {
        UserAccount account = authService.authenticate(credentials.username(), credentials.password()).orElse(null);
        if (account == null) {
            loginView.showError("Invalid username or password.");
            return;
        }

        if (account.role() != role) {
            loginView.showError("Selected role does not match this account.");
            return;
        }

        loginView.clearError();
        navigationController.setCurrentRole(account.role());
        mainLayoutView.setSidebarVisible(true);
        mainLayoutView.setVisibleOptions(navigationService.getAccessibleOptions(account.role()));
        navigationController.initializeDefaultView();
    }
}
