package com.osdl.hotel.controller;

import java.time.LocalDate;

import com.osdl.hotel.model.DashboardReport;
import com.osdl.hotel.service.DashboardService;
import com.osdl.hotel.view.DashboardView;
import com.osdl.hotel.view.MainLayoutView;

import javafx.concurrent.Task;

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
        dashboardView.setReportGenerationInProgress(true);

        Task<DashboardReport> generateReportTask = new Task<>() {
            @Override
            protected DashboardReport call() {
                return dashboardService.generateDailyReport(reportDate);
            }
        };

        generateReportTask.setOnSucceeded(event -> {
            dashboardView.setReportGenerationInProgress(false);
            dashboardView.renderReport(generateReportTask.getValue());
        });

        generateReportTask.setOnFailed(event -> {
            dashboardView.setReportGenerationInProgress(false);

            Throwable exception = generateReportTask.getException();
            if (exception instanceof IllegalArgumentException illegalArgumentException) {
                dashboardView.showError(illegalArgumentException.getMessage());
            } else {
                String message = exception == null ? "Unknown error" : exception.getMessage();
                dashboardView.showError("Failed to generate dashboard report: " + message);
            }
        });

        Thread worker = new Thread(generateReportTask, "dashboard-report-worker");
        worker.setDaemon(true);
        worker.start();
    }
}
