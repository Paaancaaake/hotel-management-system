package com.osdl.hotel.controller;

import java.time.LocalDate;

import com.osdl.hotel.model.DashboardReport;
import com.osdl.hotel.service.DashboardService;
import com.osdl.hotel.view.DashboardView;
import com.osdl.hotel.view.MainLayoutView;

public class DashboardController {

    private final DashboardService dashboardService;
    private final MainLayoutView mainLayoutView;
    private final DashboardView dashboardView;

    public DashboardController(
            DashboardService dashboardService,
            MainLayoutView mainLayoutView,
            DashboardView dashboardView
    ) {
        this.dashboardService = dashboardService;
        this.mainLayoutView = mainLayoutView;
        this.dashboardView = dashboardView;

        wireHandlers();
    }

    private void wireHandlers() {
        dashboardView.setGenerateReportHandler(this::generateReport);
    }

    public void showDashboardScreen() {
        dashboardView.refreshForScreenSwitch();
        mainLayoutView.showScreen("Dashboard", dashboardView.getRoot());
    }

    public void onProjectClose() {
        dashboardView.clearForProjectClose();
    }

    private void generateReport(LocalDate reportDate) {
        try {
            DashboardReport report = dashboardService.generateDailyReport(reportDate);
            dashboardView.renderReport(report);
        } catch (IllegalArgumentException exception) {
            dashboardView.showError(exception.getMessage());
        } catch (RuntimeException exception) {
            dashboardView.showError("Failed to generate dashboard report: " + exception.getMessage());
        }
    }
}
