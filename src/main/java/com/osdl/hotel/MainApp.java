package com.osdl.hotel;

import java.nio.file.Path;

import com.osdl.hotel.controller.CheckInController;
import com.osdl.hotel.controller.CheckOutController;
import com.osdl.hotel.controller.DashboardController;
import com.osdl.hotel.controller.InventoryController;
import com.osdl.hotel.controller.LoginController;
import com.osdl.hotel.controller.MakeBookingController;
import com.osdl.hotel.controller.ManageBookingController;
import com.osdl.hotel.controller.ManageReceptionistsController;
import com.osdl.hotel.controller.NavigationController;
import com.osdl.hotel.repository.BookingFileRepository;
import com.osdl.hotel.repository.RoomOccupancyFileRepository;
import com.osdl.hotel.repository.RoomTypeFileRepository;
import com.osdl.hotel.service.AuthService;
import com.osdl.hotel.service.BookingService;
import com.osdl.hotel.service.CheckInService;
import com.osdl.hotel.service.CheckOutService;
import com.osdl.hotel.service.DashboardService;
import com.osdl.hotel.service.InventoryService;
import com.osdl.hotel.service.NavigationService;
import com.osdl.hotel.view.BookingSummaryView;
import com.osdl.hotel.view.CheckInView;
import com.osdl.hotel.view.CheckOutView;
import com.osdl.hotel.view.CustomerDetailsView;
import com.osdl.hotel.view.DashboardView;
import com.osdl.hotel.view.LoginView;
import com.osdl.hotel.view.MainLayoutView;
import com.osdl.hotel.view.MakeBookingView;
import com.osdl.hotel.view.ManageBookingView;
import com.osdl.hotel.view.ManageInventoryView;
import com.osdl.hotel.view.ManageReceptionistsView;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static final double LAPTOP_16_WIDTH = 1536;
    private static final double LAPTOP_16_HEIGHT = 960;

    @Override
    public void start(Stage stage) {
        NavigationService navigationService = new NavigationService();
        MainLayoutView mainLayoutView = new MainLayoutView();

        RoomTypeFileRepository roomTypeFileRepository = new RoomTypeFileRepository(Path.of("data", "room-types.txt"));
        BookingFileRepository bookingFileRepository = new BookingFileRepository(Path.of("data", "bookings.txt"));
        RoomOccupancyFileRepository roomOccupancyFileRepository = new RoomOccupancyFileRepository(
            Path.of("data", "room-occupancy.txt")
        );
        InventoryService inventoryService = new InventoryService(roomTypeFileRepository);
        DashboardService dashboardService = new DashboardService(inventoryService, bookingFileRepository);

        BookingService bookingService = new BookingService(
            inventoryService,
            bookingFileRepository,
            roomOccupancyFileRepository
        );
        CheckInService checkInService = new CheckInService(
            bookingService,
            inventoryService,
            roomOccupancyFileRepository
        );
        CheckOutService checkOutService = new CheckOutService(
            bookingService,
            inventoryService,
            roomOccupancyFileRepository
        );
        MakeBookingView makeBookingView = new MakeBookingView();
        BookingSummaryView bookingSummaryView = new BookingSummaryView();
        CustomerDetailsView customerDetailsView = new CustomerDetailsView();
        MakeBookingController makeBookingController = new MakeBookingController(
            bookingService,
            mainLayoutView,
            makeBookingView,
            bookingSummaryView,
            customerDetailsView
        );

        ManageBookingView manageBookingView = new ManageBookingView();
        ManageBookingController manageBookingController = new ManageBookingController(
            bookingService,
            mainLayoutView,
            manageBookingView,
            makeBookingController
        );

        CheckInView checkInView = new CheckInView();
        CheckInController checkInController = new CheckInController(
            checkInService,
            mainLayoutView,
            checkInView
        );

        CheckOutView checkOutView = new CheckOutView();
        CheckOutController checkOutController = new CheckOutController(
            checkOutService,
            mainLayoutView,
            checkOutView
        );

        DashboardView dashboardView = new DashboardView();
        DashboardController dashboardController = new DashboardController(
            dashboardService,
            mainLayoutView,
            dashboardView
        );

        ManageInventoryView manageInventoryView = new ManageInventoryView();
        InventoryController inventoryController = new InventoryController(
            inventoryService,
            mainLayoutView,
            manageInventoryView
        );

        AuthService authService = new AuthService();
        ManageReceptionistsView manageReceptionistsView = new ManageReceptionistsView();
        ManageReceptionistsController manageReceptionistsController = new ManageReceptionistsController(
            authService,
            mainLayoutView,
            manageReceptionistsView
        );

        NavigationController navigationController = new NavigationController(
            navigationService,
            mainLayoutView,
            dashboardController,
            inventoryController,
            makeBookingController,
            manageBookingController,
            checkInController,
            checkOutController,
            manageReceptionistsController
        );

        LoginView loginView = new LoginView();
        LoginController loginController = new LoginController(
            authService,
            navigationService,
            navigationController,
            mainLayoutView,
            loginView
        );

        mainLayoutView.setNavigationHandler(navigationController::onOptionSelected);
        navigationController.setLogoutHandler(loginController::showLoginScreen);
        loginController.showLoginScreen();

        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        double startWidth = Math.min(LAPTOP_16_WIDTH, visualBounds.getWidth() * 0.98);
        double startHeight = Math.min(LAPTOP_16_HEIGHT, visualBounds.getHeight() * 0.95);

        Scene scene = new Scene(mainLayoutView.getRoot(), startWidth, startHeight);
        stage.setTitle("Hotel Management System");
        stage.setScene(scene);
        stage.setMinWidth(1200);
        stage.setMinHeight(760);
        stage.setOnCloseRequest(event -> dashboardController.onProjectClose());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
