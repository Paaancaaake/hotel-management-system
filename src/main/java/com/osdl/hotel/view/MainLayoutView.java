package com.osdl.hotel.view;

import com.osdl.hotel.model.SidebarOption;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MainLayoutView {

    private static final double SIDEBAR_WIDTH = 250;

    private final BorderPane root;
    private final Label contentTitle;
    private final Label placeholderLabel;
    private final VBox contentBody;
    private final Map<SidebarOption, Button> optionButtons;
    private Consumer<SidebarOption> navigationHandler;

    public MainLayoutView() {
        this.root = new BorderPane();
        this.contentTitle = new Label("Dashboard");
        this.placeholderLabel = new Label("Select an option from the sidebar.");
        this.contentBody = new VBox();
        this.optionButtons = new EnumMap<>(SidebarOption.class);

        configureLayout();
    }

    private void configureLayout() {
        root.setLeft(buildPermanentSidebar());
        root.setCenter(buildContentArea());
    }

    // The sidebar has fixed width and no collapse/close control, so it stays open permanently.
    private VBox buildPermanentSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(24, 16, 24, 16));
        sidebar.setStyle("-fx-background-color: #1F2937;");

        sidebar.setMinWidth(SIDEBAR_WIDTH);
        sidebar.setPrefWidth(SIDEBAR_WIDTH);
        sidebar.setMaxWidth(SIDEBAR_WIDTH);

        Label title = new Label("Hotel Menu");
        title.setStyle("-fx-text-fill: #F9FAFB;");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));

        sidebar.getChildren().add(title);

        for (SidebarOption option : SidebarOption.values()) {
            Button button = createSidebarButton(option);
            optionButtons.put(option, button);
            sidebar.getChildren().add(button);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);

        return sidebar;
    }

    private Button createSidebarButton(SidebarOption option) {
        Button button = new Button(option.getDisplayName());
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle(inactiveStyle());
        button.setOnAction(event -> {
            if (navigationHandler != null) {
                navigationHandler.accept(option);
            }
        });
        return button;
    }

    private VBox buildContentArea() {
        VBox content = new VBox();
        content.setPadding(new Insets(26, 30, 26, 30));
        content.setAlignment(Pos.TOP_LEFT);
        content.setStyle("-fx-background-color: #F3F4F6;");
        VBox.setVgrow(content, Priority.ALWAYS);

        contentTitle.setFont(Font.font("System", FontWeight.BOLD, 28));
        contentTitle.setStyle("-fx-text-fill: #111827;");

        HBox divider = new HBox();
        divider.setMinHeight(1);
        divider.setPrefHeight(1);
        divider.setMaxHeight(1);
        divider.setStyle("-fx-background-color: #D1D5DB;");

        placeholderLabel.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 14px;");
        placeholderLabel.setWrapText(true);

        contentBody.getChildren().setAll(placeholderLabel);
        VBox.setVgrow(contentBody, Priority.ALWAYS);

        content.getChildren().addAll(contentTitle, divider, contentBody);
        return content;
    }

    public Parent getRoot() {
        return root;
    }

    public void setNavigationHandler(Consumer<SidebarOption> navigationHandler) {
        this.navigationHandler = navigationHandler;
    }

    public void showScreenTitle(String title) {
        contentTitle.setText(title);
    }

    public void showScreen(String title, Node contentNode) {
        showScreenTitle(title);
        contentBody.getChildren().setAll(contentNode);
    }

    public void showPlaceholderMessage(String title, String message) {
        showScreenTitle(title);
        placeholderLabel.setText(message);
        contentBody.getChildren().setAll(placeholderLabel);
    }

    public void markActiveOption(SidebarOption activeOption) {
        optionButtons.forEach((option, button) -> {
            if (option == activeOption) {
                button.setStyle(activeStyle());
            } else {
                button.setStyle(inactiveStyle());
            }
        });
    }

    private String inactiveStyle() {
        return "-fx-background-color: transparent;"
                + "-fx-text-fill: #D1D5DB;"
                + "-fx-font-size: 14px;"
                + "-fx-padding: 12 10 12 10;";
    }

    private String activeStyle() {
        return "-fx-background-color: #0EA5E9;"
                + "-fx-text-fill: #0B1120;"
                + "-fx-font-size: 14px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 12 10 12 10;";
    }
}
