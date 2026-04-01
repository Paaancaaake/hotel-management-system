package com.osdl.hotel.view;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import com.osdl.hotel.model.SidebarOption;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MainLayoutView {

    private static final double SIDEBAR_WIDTH = 250;
    private static final Insets CONTENT_PADDING = new Insets(26, 30, 26, 30);

    private final BorderPane root;
    private final VBox contentArea;
    private final Label contentTitle;
    private final Label placeholderLabel;
    private final VBox contentBody;
    private final Map<SidebarOption, Button> optionButtons;
    private VBox sidebar;
    private Consumer<SidebarOption> navigationHandler;

    public MainLayoutView() {
        this.root = new BorderPane();
        this.contentArea = new VBox();
        this.contentTitle = new Label("Welcome");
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
        sidebar = new VBox(10);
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
        contentArea.setPadding(CONTENT_PADDING);
        contentArea.setAlignment(Pos.TOP_LEFT);
        contentArea.setStyle("-fx-background-color: #F3F4F6;");
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        contentTitle.setFont(Font.font("System", FontWeight.BOLD, 28));
        contentTitle.setStyle("-fx-text-fill: #111827;");

        placeholderLabel.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 14px;");
        placeholderLabel.setWrapText(true);

        contentBody.getChildren().clear();
        contentBody.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        contentBody.setStyle("-fx-background-color: #E5E7EB;");
        VBox.setVgrow(contentBody, Priority.ALWAYS);

        contentArea.getChildren().addAll(contentTitle, contentBody);
        return contentArea;
    }

    public Parent getRoot() {
        return root;
    }

    public void setNavigationHandler(Consumer<SidebarOption> navigationHandler) {
        this.navigationHandler = navigationHandler;
    }

    public void setSidebarVisible(boolean visible) {
        if (sidebar == null) {
            return;
        }
        sidebar.setVisible(visible);
        sidebar.setManaged(visible);
    }

    public void setVisibleOptions(Set<SidebarOption> visibleOptions) {
        optionButtons.forEach((option, button) -> {
            boolean isVisible = visibleOptions.contains(option);
            button.setVisible(isVisible);
            button.setManaged(isVisible);
        });
    }

    public void showScreenTitle(String title) {
        contentTitle.setText(title);
    }

    public void showScreen(String title, Node contentNode) {
        showScreenTitle(title);
        contentTitle.setManaged(true);
        contentTitle.setVisible(true);
        contentArea.setPadding(CONTENT_PADDING);
        contentBody.setStyle("");
        contentBody.getChildren().setAll(contentNode);
    }

    public void showImmersiveScreen(Node contentNode) {
        contentTitle.setManaged(false);
        contentTitle.setVisible(false);
        contentArea.setPadding(Insets.EMPTY);
        contentBody.setStyle("");
        contentBody.setAlignment(Pos.TOP_LEFT);
        contentBody.setFillWidth(true);
        if (contentNode instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
            region.setMaxHeight(Double.MAX_VALUE);
            VBox.setVgrow(region, Priority.ALWAYS);
        }
        contentBody.getChildren().setAll(contentNode);
        clearActiveOption();
    }

    public void showPlaceholderMessage(String title, String message) {
        showScreenTitle(title);
        contentTitle.setManaged(true);
        contentTitle.setVisible(true);
        contentArea.setPadding(CONTENT_PADDING);
        contentBody.setStyle("");
        placeholderLabel.setText(message);
        contentBody.getChildren().setAll(placeholderLabel);
    }

    public void showLandingScreen() {
        contentTitle.setManaged(false);
        contentTitle.setVisible(false);
        contentArea.setPadding(Insets.EMPTY);
        contentBody.getChildren().clear();
        contentBody.setStyle("-fx-background-color: #E5E7EB;");
        clearActiveOption();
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

    private void clearActiveOption() {
        optionButtons.values().forEach(button -> button.setStyle(inactiveStyle()));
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
