package com.osdl.hotel.view;

import java.time.LocalDate;
import java.util.function.Consumer;

import com.osdl.hotel.model.DashboardReport;
import com.osdl.hotel.model.DashboardRoomTypeMetric;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class DashboardView {

    private final ScrollPane root;
    private final VBox content;
    private final DatePicker reportDatePicker;
    private final Button generateReportButton;
    private final Label statusLabel;

    private final Label totalRoomsValue;
    private final Label bookedRoomsValue;
    private final Label occupancyRateValue;
    private final Label revenueValue;
    private final Label revParValue;
    private final Label adrValue;
    private final VBox totalRoomsCard;
    private final VBox bookedRoomsCard;
    private final VBox occupancyRateCard;
    private final VBox revenueCard;
    private final VBox revParCard;
    private final VBox adrCard;
    private final VBox occupancySectionCard;
    private final VBox revenueSectionCard;

    private final FlowPane roomTypeCards;
    private final PieChart revenuePieChart;
    private final Label chartEmptyState;
    private final Pane revenueDiagramPane;

    private Consumer<LocalDate> generateReportHandler;

    public DashboardView() {
        this.root = new ScrollPane();
        this.content = new VBox(14);
        this.reportDatePicker = new DatePicker(LocalDate.now());
        this.generateReportButton = new Button("Generate Report");
        this.statusLabel = new Label();

        this.totalRoomsValue = metricValueLabel("0");
        this.bookedRoomsValue = metricValueLabel("0");
        this.occupancyRateValue = metricValueLabel("0.00%");
        this.revenueValue = metricValueLabel("0.00 L");
        this.revParValue = metricValueLabel("0.00");
        this.adrValue = metricValueLabel("0.00");

        this.totalRoomsCard = metricCard("Total Rooms", totalRoomsValue);
        this.bookedRoomsCard = metricCard("Booked Rooms", bookedRoomsValue);
        this.occupancyRateCard = metricCard("Occupancy Rate", occupancyRateValue);
        this.revenueCard = metricCard("Revenue (Lakhs)", revenueValue);
        this.revParCard = metricCard("RevPAR", revParValue);
        this.adrCard = metricCard("ADR", adrValue);
        this.occupancySectionCard = new VBox();
        this.revenueSectionCard = new VBox();

        this.roomTypeCards = new FlowPane();
        this.revenuePieChart = new PieChart();
        this.chartEmptyState = new Label("Revenue contribution appears after report generation.");
        this.revenueDiagramPane = new Pane();

        configureLayout();
    }

    private void configureLayout() {
        root.setFitToWidth(true);
        root.setPannable(true);
        root.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setStyle("-fx-background-color: transparent;"
            + "-fx-background-insets: 0;"
            + "-fx-padding: 0;"
            + "-fx-border-color: transparent;");
        root.setContent(content);

        content.setPadding(new Insets(18, 4, 18, 4));
        content.setStyle("-fx-background-color: linear-gradient(to bottom, #EEF6FF 0%, #F8FAFC 40%, #F1F5F9 100%);");

        HBox controls = new HBox(12);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.setPadding(new Insets(12));
        controls.setStyle("-fx-background-color: #FFFFFF;"
                + "-fx-background-radius: 14;"
                + "-fx-border-radius: 14;"
                + "-fx-border-color: #D6E4FF;"
                + "-fx-border-width: 1;"
                + "-fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.12), 16, 0.2, 0, 4);");

        Label dateLabel = new Label("Report Date");
        dateLabel.setStyle("-fx-text-fill: #0F172A; -fx-font-size: 13px; -fx-font-weight: bold;");
        reportDatePicker.setPromptText("Select date");
        reportDatePicker.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #BFDBFE; -fx-border-radius: 8; -fx-background-radius: 8;");
        generateReportButton.setStyle("-fx-background-color: #0F766E; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 14 9 14;");
        generateReportButton.setOnAction(event -> {
            if (generateReportHandler != null) {
                generateReportHandler.accept(reportDatePicker.getValue());
            }
        });

        Region controlsSpacer = new Region();
        HBox.setHgrow(controlsSpacer, javafx.scene.layout.Priority.ALWAYS);
        controls.getChildren().addAll(dateLabel, reportDatePicker, generateReportButton, controlsSpacer);

        Label occupancySectionTitle = sectionTitle("Occupancy Overview");
        GridPane occupancyMetricGrid = new GridPane();
        occupancyMetricGrid.setHgap(12);
        occupancyMetricGrid.setVgap(12);

        occupancyMetricGrid.add(totalRoomsCard, 0, 0);
        occupancyMetricGrid.add(bookedRoomsCard, 1, 0);
        occupancyMetricGrid.add(occupancyRateCard, 2, 0);

        VBox roomTypeSection = new VBox(8);
        Label roomTypeHeading = sectionSubtitle("Occupancy By Room Type");

        roomTypeCards.setHgap(12);
        roomTypeCards.setVgap(12);
        roomTypeCards.setPadding(new Insets(2));

        roomTypeSection.getChildren().addAll(roomTypeHeading, roomTypeCards);
        configureSectionCard(occupancySectionCard, occupancySectionTitle, occupancyMetricGrid, roomTypeSection);

        Label revenueSectionTitle = sectionTitle("Revenue Insights");
        GridPane revenueMetricGrid = new GridPane();
        revenueMetricGrid.setHgap(12);
        revenueMetricGrid.setVgap(12);
        revenueMetricGrid.add(revenueCard, 0, 0);
        revenueMetricGrid.add(revParCard, 1, 0);
        revenueMetricGrid.add(adrCard, 2, 0);

        VBox chartSection = new VBox(8);

        revenuePieChart.setTitle("");
        revenuePieChart.setLabelsVisible(false);
        revenuePieChart.setLegendVisible(true);
        revenuePieChart.setPrefHeight(460);
        revenuePieChart.setPrefWidth(520);
        revenuePieChart.setLayoutX(20);
        revenuePieChart.setLayoutY(20);

        revenueDiagramPane.setPrefSize(900, 520);
        revenueDiagramPane.getChildren().setAll(revenuePieChart);
        chartEmptyState.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");

        chartSection.getChildren().addAll(revenueDiagramPane, chartEmptyState);
        configureSectionCard(revenueSectionCard, revenueSectionTitle, revenueMetricGrid, chartSection);

        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-padding: 4 4 0 4;");

        content.getChildren().addAll(
                controls,
                occupancySectionCard,
                revenueSectionCard,
                statusLabel
        );

        clearReport();
    }

    private VBox metricCard(String title, Label valueLabel) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155; -fx-font-weight: bold;");

        VBox card = new VBox(6, titleLabel, valueLabel);
        card.setPadding(new Insets(12));
        card.setPrefWidth(230);
        card.setStyle("-fx-background-color: linear-gradient(to bottom right, #F8FAFC, #E2E8F0);"
            + "-fx-border-color: #94A3B8;"
                + "-fx-background-radius: 12;"
                + "-fx-border-radius: 12;"
                + "-fx-border-width: 1;"
                + "-fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.08), 10, 0.15, 0, 2);");
        return card;
    }

    private Label metricValueLabel(String value) {
        Label label = new Label(value);
        label.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        return label;
    }

    private VBox roomTypeOccupancyCard(DashboardRoomTypeMetric metric) {
        Label name = new Label(metric.getRoomTypeName());
        name.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label total = new Label("Total Rooms: " + metric.getTotalRooms());
        Label booked = new Label("Booked Rooms: " + metric.getBookedRooms());
        Label occupancy = new Label("Occupancy: " + formatPercent(metric.getOccupancyRate()));

        total.setStyle("-fx-font-size: 13px; -fx-text-fill: #1F2937;");
        booked.setStyle("-fx-font-size: 13px; -fx-text-fill: #1F2937;");
        occupancy.setStyle("-fx-font-size: 13px; -fx-text-fill: #1F2937;");

        VBox card = new VBox(6, name, total, booked, occupancy);
        card.setPadding(new Insets(12));
        card.setPrefWidth(230);
        applyOccupancyThemeToCard(card, metric.getOccupancyRate());
        return card;
    }

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        return label;
    }

    private Label sectionSubtitle(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        return label;
    }

    private void configureSectionCard(VBox card, Label title, Node... children) {
        card.getChildren().clear();
        card.setSpacing(12);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: #FFFFFF;"
                + "-fx-border-color: #DBEAFE;"
                + "-fx-border-width: 1;"
                + "-fx-background-radius: 16;"
                + "-fx-border-radius: 16;"
                + "-fx-effect: dropshadow(gaussian, rgba(30, 41, 59, 0.1), 14, 0.16, 0, 4);");
        card.getChildren().add(title);
        card.getChildren().addAll(children);
    }

    public Parent getRoot() {
        return root;
    }

    public void setGenerateReportHandler(Consumer<LocalDate> generateReportHandler) {
        this.generateReportHandler = generateReportHandler;
    }

    public void setReportGenerationInProgress(boolean inProgress) {
        generateReportButton.setDisable(inProgress);
        if (inProgress) {
            statusLabel.setStyle("-fx-text-fill: #1D4ED8; -fx-font-weight: bold;");
            statusLabel.setText("Generating report...");
        }
    }

    public void refreshForScreenSwitch() {
        reportDatePicker.setValue(null);
        clearReport();
        root.setVvalue(0);
    }

    public void clearForProjectClose() {
        refreshForScreenSwitch();
    }

    public void renderReport(DashboardReport report) {
        occupancySectionCard.setManaged(true);
        occupancySectionCard.setVisible(true);
        revenueSectionCard.setManaged(true);
        revenueSectionCard.setVisible(true);

        totalRoomsValue.setText(String.valueOf(report.getTotalRooms()));
        bookedRoomsValue.setText(String.valueOf(report.getBookedRooms()));
        occupancyRateValue.setText(formatPercent(report.getOccupancyRate()));
        revenueValue.setText(formatLakhs(report.getRevenue()));
        revParValue.setText(formatMoney(report.getRevPar()));
        adrValue.setText(formatMoney(report.getAdr()));
        applyThemeToSummaryCards(report.getOccupancyRate());

        roomTypeCards.getChildren().clear();
        for (DashboardRoomTypeMetric metric : report.getRoomTypeMetrics()) {
            roomTypeCards.getChildren().add(roomTypeOccupancyCard(metric));
        }

        revenuePieChart.getData().clear();
        for (DashboardRoomTypeMetric metric : report.getRoomTypeMetrics()) {
            if (metric.getRevenue() <= 0.0) {
                continue;
            }
            PieChart.Data slice = new PieChart.Data(metric.getRoomTypeName(), metric.getRevenue());
            revenuePieChart.getData().add(slice);
        }

        if (revenuePieChart.getData().isEmpty()) {
            revenuePieChart.getData().add(new PieChart.Data("No Revenue", 1));
            chartEmptyState.setVisible(true);
            chartEmptyState.setManaged(true);
            revenueDiagramPane.getChildren().setAll(revenuePieChart);
        } else {
            chartEmptyState.setVisible(false);
            chartEmptyState.setManaged(false);
            revenueDiagramPane.getChildren().setAll(revenuePieChart);
            addPercentageTooltips(report);
        }

        statusLabel.setStyle("-fx-text-fill: #065F46; -fx-font-weight: bold;");
        statusLabel.setText("Report generated for " + report.getReportDate() + ".");
    }

    public void clearReport() {
        occupancySectionCard.setManaged(false);
        occupancySectionCard.setVisible(false);
        revenueSectionCard.setManaged(false);
        revenueSectionCard.setVisible(false);

        totalRoomsValue.setText("0");
        bookedRoomsValue.setText("0");
        occupancyRateValue.setText("0.00%");
        revenueValue.setText("0.00 L");
        revParValue.setText("0.00");
        adrValue.setText("0.00");
        applyThemeToSummaryCards(0.0);

        roomTypeCards.getChildren().clear();

        revenuePieChart.getData().clear();
        revenuePieChart.getData().add(new PieChart.Data("No Revenue", 1));
        revenueDiagramPane.getChildren().setAll(revenuePieChart);
        chartEmptyState.setVisible(true);
        chartEmptyState.setManaged(true);

        statusLabel.setText("");
    }

    public void showError(String message) {
        occupancySectionCard.setManaged(false);
        occupancySectionCard.setVisible(false);
        revenueSectionCard.setManaged(false);
        revenueSectionCard.setVisible(false);
        statusLabel.setStyle("-fx-text-fill: #991B1B; -fx-font-weight: bold;");
        statusLabel.setText(message);
    }

    private String formatPercent(double value) {
        return String.format("%.2f%%", value);
    }

    private String formatMoney(double value) {
        return String.format("%.2f", value);
    }

    private String formatLakhs(double value) {
        return String.format("%.2f L", value / 100000.0);
    }

    private void applyThemeToSummaryCards(double occupancyRate) {
        applyDefaultThemeToCard(totalRoomsCard);
        applyDefaultThemeToCard(bookedRoomsCard);
        applyOccupancyThemeToCard(occupancyRateCard, occupancyRate);
        applyDefaultThemeToCard(revenueCard);
        applyDefaultThemeToCard(revParCard);
    }

    private void applyDefaultThemeToCard(VBox card) {
        card.setStyle("-fx-background-color: linear-gradient(to bottom right, #F8FAFC, #E2E8F0);"
                + "-fx-border-color: #94A3B8;"
                + "-fx-background-radius: 12;"
                + "-fx-border-radius: 12;"
                + "-fx-border-width: 1;"
                + "-fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.08), 10, 0.15, 0, 2);");
    }

    private void applyOccupancyThemeToCard(VBox card, double occupancyRate) {
        String gradient;
        String border;

        if (occupancyRate < 50.0) {
            gradient = "linear-gradient(to bottom right, #FFF1F2, #FEE2E2)";
            border = "#FCA5A5";
        } else if (occupancyRate <= 75.0) {
            gradient = "linear-gradient(to bottom right, #FFFBEB, #FEF3C7)";
            border = "#FCD34D";
        } else {
            gradient = "linear-gradient(to bottom right, #ECFDF5, #D1FAE5)";
            border = "#86EFAC";
        }

        card.setStyle("-fx-background-color: " + gradient + ";"
                + "-fx-border-color: " + border + ";"
                + "-fx-background-radius: 12;"
                + "-fx-border-radius: 12;"
                + "-fx-border-width: 1.2;"
                + "-fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.08), 10, 0.15, 0, 2);");
    }

    private void addPercentageTooltips(DashboardReport report) {
        double totalRevenue = report.getRevenue();
        
        for (PieChart.Data data : revenuePieChart.getData()) {
            if (data.getNode() == null) {
                continue;
            }
            if ("No Revenue".equals(data.getName())) {
                continue;
            }
            
            double percentage = totalRevenue == 0.0 ? 0.0 : (data.getPieValue() * 100.0) / totalRevenue;
            javafx.scene.control.Tooltip tooltip = new javafx.scene.control.Tooltip(
                String.format("%s: %.1f%%", data.getName(), percentage)
            );
            tooltip.setShowDelay(javafx.util.Duration.millis(300));
            javafx.scene.control.Tooltip.install(data.getNode(), tooltip);
        }
    }
}
