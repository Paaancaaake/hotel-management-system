package com.osdl.hotel.view;

import java.time.LocalDate;
import java.util.function.Consumer;

import com.osdl.hotel.model.DashboardReport;
import com.osdl.hotel.model.DashboardRoomTypeMetric;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class DashboardView {

    private final VBox root;
    private final DatePicker reportDatePicker;
    private final Button generateReportButton;
    private final Label statusLabel;

    private final Label totalRoomsValue;
    private final Label bookedRoomsValue;
    private final Label occupancyRateValue;
    private final Label revenueValue;
    private final Label revParValue;

    private final VBox roomTypeRows;
    private final PieChart revenuePieChart;

    private Consumer<LocalDate> generateReportHandler;

    public DashboardView() {
        this.root = new VBox(14);
        this.reportDatePicker = new DatePicker(LocalDate.now());
        this.generateReportButton = new Button("Generate Report");
        this.statusLabel = new Label();

        this.totalRoomsValue = metricValueLabel("0");
        this.bookedRoomsValue = metricValueLabel("0");
        this.occupancyRateValue = metricValueLabel("0.00%");
        this.revenueValue = metricValueLabel("0.00");
        this.revParValue = metricValueLabel("0.00");

        this.roomTypeRows = new VBox(0);
        this.revenuePieChart = new PieChart();

        configureLayout();
    }

    private void configureLayout() {
        root.setPadding(new Insets(14, 0, 0, 0));

        Label heading = new Label("Daily Dashboard Report");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        HBox controls = new HBox(12);
        controls.setAlignment(Pos.CENTER_LEFT);

        reportDatePicker.setPromptText("Select date");
        generateReportButton.setStyle("-fx-background-color: #0F766E; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 14 9 14;");
        generateReportButton.setOnAction(event -> {
            if (generateReportHandler != null) {
                generateReportHandler.accept(reportDatePicker.getValue());
            }
        });

        controls.getChildren().addAll(new Label("Date"), reportDatePicker, generateReportButton);

        GridPane metricGrid = new GridPane();
        metricGrid.setHgap(10);
        metricGrid.setVgap(10);

        metricGrid.add(metricCard("Total Rooms", totalRoomsValue), 0, 0);
        metricGrid.add(metricCard("Booked Rooms", bookedRoomsValue), 1, 0);
        metricGrid.add(metricCard("Occupancy Rate", occupancyRateValue), 2, 0);
        metricGrid.add(metricCard("Revenue", revenueValue), 0, 1);
        metricGrid.add(metricCard("RevPAR", revParValue), 1, 1);

        VBox roomTypeSection = new VBox(8);
        Label roomTypeHeading = new Label("Occupancy By Room Type");
        roomTypeHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        roomTypeRows.getChildren().add(buildRoomTypeHeaderRow());
        ScrollPane roomTypeScroll = new ScrollPane(roomTypeRows);
        roomTypeScroll.setFitToWidth(true);
        roomTypeScroll.setPrefHeight(260);
        roomTypeScroll.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1; -fx-border-radius: 8; -fx-background-radius: 8;");

        roomTypeSection.getChildren().addAll(roomTypeHeading, roomTypeScroll);

        VBox chartSection = new VBox(8);
        Label chartHeading = new Label("Revenue Contribution By Room Type");
        chartHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        revenuePieChart.setTitle("Revenue Split");
        revenuePieChart.setLabelsVisible(true);
        revenuePieChart.setLegendVisible(true);
        revenuePieChart.setPrefHeight(300);

        chartSection.getChildren().addAll(chartHeading, revenuePieChart);

        statusLabel.setWrapText(true);

        root.getChildren().addAll(heading, controls, metricGrid, roomTypeSection, chartSection, statusLabel);
        VBox.setVgrow(roomTypeSection, Priority.NEVER);

        clearReport();
    }

    private VBox metricCard(String title, Label valueLabel) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155; -fx-font-weight: bold;");

        VBox card = new VBox(6, titleLabel, valueLabel);
        card.setPadding(new Insets(10));
        card.setPrefWidth(230);
        card.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CBD5E1; -fx-background-radius: 10; -fx-border-radius: 10;");
        return card;
    }

    private Label metricValueLabel(String value) {
        Label label = new Label(value);
        label.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        return label;
    }

    private HBox buildRoomTypeHeaderRow() {
        HBox row = new HBox();
        row.setStyle("-fx-background-color: #E2E8F0; -fx-border-color: #CBD5E1;");
        row.getChildren().addAll(
                roomTypeCell("Room Type", 190, true),
                roomTypeCell("Total", 80, true),
                roomTypeCell("Booked", 90, true),
                roomTypeCell("Occupancy %", 120, true),
                roomTypeCell("Revenue", 140, true)
        );
        return row;
    }

    private HBox buildRoomTypeDataRow(DashboardRoomTypeMetric metric, int rowIndex) {
        HBox row = new HBox();
        String background = rowIndex % 2 == 0 ? "#FFFFFF" : "#F8FAFC";
        row.setStyle("-fx-background-color: " + background + "; -fx-border-color: #E2E8F0;");

        row.getChildren().addAll(
                roomTypeCell(metric.getRoomTypeName(), 190, false),
                roomTypeCell(String.valueOf(metric.getTotalRooms()), 80, false),
                roomTypeCell(String.valueOf(metric.getBookedRooms()), 90, false),
                roomTypeCell(formatPercent(metric.getOccupancyRate()), 120, false),
                roomTypeCell(formatMoney(metric.getRevenue()), 140, false)
        );
        return row;
    }

    private Label roomTypeCell(String text, double width, boolean header) {
        Label label = new Label(text);
        label.setMinWidth(width);
        label.setPrefWidth(width);
        label.setPadding(new Insets(10, 8, 10, 8));
        label.setStyle(header
                ? "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #111827;"
                : "-fx-font-size: 13px; -fx-text-fill: #1F2937;");
        return label;
    }

    public Parent getRoot() {
        return root;
    }

    public void setGenerateReportHandler(Consumer<LocalDate> generateReportHandler) {
        this.generateReportHandler = generateReportHandler;
    }

    public void renderReport(DashboardReport report) {
        totalRoomsValue.setText(String.valueOf(report.getTotalRooms()));
        bookedRoomsValue.setText(String.valueOf(report.getBookedRooms()));
        occupancyRateValue.setText(formatPercent(report.getOccupancyRate()));
        revenueValue.setText(formatMoney(report.getRevenue()));
        revParValue.setText(formatMoney(report.getRevPar()));

        roomTypeRows.getChildren().setAll(buildRoomTypeHeaderRow());
        for (int index = 0; index < report.getRoomTypeMetrics().size(); index++) {
            DashboardRoomTypeMetric metric = report.getRoomTypeMetrics().get(index);
            roomTypeRows.getChildren().add(buildRoomTypeDataRow(metric, index));
        }

        revenuePieChart.getData().clear();
        for (DashboardRoomTypeMetric metric : report.getRoomTypeMetrics()) {
            if (metric.getRevenue() <= 0.0) {
                continue;
            }
            revenuePieChart.getData().add(new PieChart.Data(metric.getRoomTypeName(), metric.getRevenue()));
        }

        if (revenuePieChart.getData().isEmpty()) {
            revenuePieChart.getData().add(new PieChart.Data("No Revenue", 1));
        }

        statusLabel.setStyle("-fx-text-fill: #065F46; -fx-font-weight: bold;");
        statusLabel.setText("Report generated for " + report.getReportDate() + ".");
    }

    public void clearReport() {
        totalRoomsValue.setText("0");
        bookedRoomsValue.setText("0");
        occupancyRateValue.setText("0.00%");
        revenueValue.setText("0.00");
        revParValue.setText("0.00");

        roomTypeRows.getChildren().setAll(buildRoomTypeHeaderRow());

        revenuePieChart.getData().clear();
        revenuePieChart.getData().add(new PieChart.Data("No Revenue", 1));

        statusLabel.setText("");
    }

    public void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: #991B1B; -fx-font-weight: bold;");
        statusLabel.setText(message);
    }

    private String formatPercent(double value) {
        return String.format("%.2f%%", value);
    }

    private String formatMoney(double value) {
        return String.format("%.2f", value);
    }
}
