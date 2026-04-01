package com.osdl.hotel.view;

import java.util.function.BiConsumer;

import com.osdl.hotel.model.UserRole;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoginView {

    private static final String LOGIN_IMAGE_PATH = "/images/landing-photo.png";

    private final StackPane root;
    private final ImageView backgroundImageView;
    private final VBox loginCard;
    private final HBox roleButtonsRow;
    private final Label messageLabel;
    private final Button adminLoginButton;
    private final Button employeeLoginButton;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final Button continueButton;

    private BiConsumer<UserRole, LoginCredentials> loginHandler;
    private UserRole selectedRole;

    public LoginView() {
        root = new StackPane();
        root.setPadding(new Insets(0));
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        root.sceneProperty().addListener((observable, oldScene, newScene) -> bindToScene(newScene));

        backgroundImageView = createBackgroundImageView();

        loginCard = new VBox(14);
        loginCard.setPadding(new Insets(24));
        loginCard.setMaxWidth(Double.MAX_VALUE);
        loginCard.setStyle("-fx-background-color: rgba(255,255,255,0.92);"
            + "-fx-background-radius: 14;"
            + "-fx-border-color: #D1D5DB;"
            + "-fx-border-radius: 14;");

        adminLoginButton = new Button("Admin");
        adminLoginButton.setMaxWidth(Double.MAX_VALUE);
        adminLoginButton.setStyle(baseRoleButtonStyle());
        adminLoginButton.setOnAction(event -> chooseRole(UserRole.ADMIN));

        employeeLoginButton = new Button("Employee");
        employeeLoginButton.setMaxWidth(Double.MAX_VALUE);
        employeeLoginButton.setStyle(baseRoleButtonStyle());
        employeeLoginButton.setOnAction(event -> chooseRole(UserRole.RECEPTIONIST));

        roleButtonsRow = new HBox(10, adminLoginButton, employeeLoginButton);
        roleButtonsRow.setAlignment(Pos.CENTER);
        adminLoginButton.setPrefWidth(170);
        employeeLoginButton.setPrefWidth(170);


        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1;");
        usernameField.setMaxWidth(240);
        usernameField.setVisible(false);
        usernameField.setManaged(false);

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1;");
        passwordField.setMaxWidth(240);
        passwordField.setVisible(false);
        passwordField.setManaged(false);

        continueButton = new Button("Continue");
        continueButton.setDefaultButton(true);
        continueButton.setMaxWidth(Double.MAX_VALUE);
        continueButton.setStyle("-fx-background-color: #0F766E; -fx-text-fill: white; -fx-font-weight: bold;");
        continueButton.setVisible(false);
        continueButton.setManaged(false);
        continueButton.setOnAction(event -> triggerLoginAttempt());

        passwordField.setOnAction(event -> triggerLoginAttempt());

        messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #B91C1C;");
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);

        Label heading = new Label("Login");
        heading.setStyle("-fx-font-size: 26px; -fx-text-fill: #0F172A; -fx-font-weight: bold;");


        loginCard.getChildren().addAll(
            heading,
            roleButtonsRow,
            usernameField,
            passwordField,
            continueButton,
            messageLabel
        );
        loginCard.setAlignment(Pos.CENTER);

        root.getChildren().addAll(backgroundImageView, loginCard);
        StackPane.setAlignment(loginCard, Pos.CENTER);
    }

    public Parent getRoot() {
        return root;
    }

    public void setLoginHandler(BiConsumer<UserRole, LoginCredentials> loginHandler) {
        this.loginHandler = loginHandler;
    }

    public void reset() {
        resetRoleSelection();
        clearError();
        usernameField.clear();
        passwordField.clear();
    }

    public void showError(String message) {
        messageLabel.setText(message);
        messageLabel.setManaged(true);
        messageLabel.setVisible(true);
    }

    public void clearError() {
        messageLabel.setText("");
        messageLabel.setManaged(false);
        messageLabel.setVisible(false);
    }

    private void chooseRole(UserRole role) {
        selectedRole = role;

        adminLoginButton.setStyle(role == UserRole.ADMIN ? activeRoleButtonStyle() : baseRoleButtonStyle());
        employeeLoginButton.setStyle(role == UserRole.RECEPTIONIST ? activeRoleButtonStyle() : baseRoleButtonStyle());

        usernameField.setVisible(true);
        usernameField.setManaged(true);
        passwordField.setVisible(true);
        passwordField.setManaged(true);
        continueButton.setVisible(true);
        continueButton.setManaged(true);
        usernameField.requestFocus();
    }

    private void resetRoleSelection() {
        selectedRole = null;
        adminLoginButton.setStyle(baseRoleButtonStyle());
        employeeLoginButton.setStyle(baseRoleButtonStyle());
        usernameField.setVisible(false);
        usernameField.setManaged(false);
        passwordField.setVisible(false);
        passwordField.setManaged(false);
        continueButton.setVisible(false);
        continueButton.setManaged(false);
    }

    private void triggerLoginAttempt() {
        if (selectedRole == null || loginHandler == null) {
            return;
        }
        loginHandler.accept(
            selectedRole,
            new LoginCredentials(usernameField.getText().trim(), passwordField.getText())
        );
    }

    public record LoginCredentials(String username, String password) {
    }

    private String baseRoleButtonStyle() {
        return "-fx-background-color: #F1F5F9;"
            + "-fx-text-fill: #0F172A;"
            + "-fx-font-weight: bold;"
            + "-fx-border-color: #CBD5E1;";
    }

    private String activeRoleButtonStyle() {
        return "-fx-background-color: #DBEAFE;"
            + "-fx-text-fill: #1E3A8A;"
            + "-fx-font-weight: bold;"
            + "-fx-border-color: #93C5FD;";
    }

    private ImageView createBackgroundImageView() {
        String resource = getClass().getResource(LOGIN_IMAGE_PATH) == null
            ? ""
            : getClass().getResource(LOGIN_IMAGE_PATH).toExternalForm();

        if (resource.isBlank()) {
            ImageView fallback = new ImageView();
            fallback.setPreserveRatio(false);
            fallback.setSmooth(true);
            fallback.setFitWidth(Double.MAX_VALUE);
            fallback.setFitHeight(Double.MAX_VALUE);
            fallback.setStyle("-fx-background-color: linear-gradient(to bottom right, #F8FAFC, #E2E8F0);");
            return fallback;
        }

        ImageView imageView = new ImageView(new Image(resource, true));
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);
        imageView.setMouseTransparent(true);
        return imageView;
    }

    private void bindToScene(Scene scene) {
        if (scene == null) {
            return;
        }

        root.minWidthProperty().bind(scene.widthProperty());
        root.minHeightProperty().bind(scene.heightProperty());
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());

        backgroundImageView.fitWidthProperty().bind(scene.widthProperty());
        backgroundImageView.fitHeightProperty().bind(scene.heightProperty());

        loginCard.prefWidthProperty().bind(scene.widthProperty().multiply(0.2));
        loginCard.maxWidthProperty().bind(scene.widthProperty().multiply(0.2));
        loginCard.maxHeightProperty().bind(scene.heightProperty().multiply(0.3));

        usernameField.prefWidthProperty().bind(loginCard.widthProperty().multiply(0.75));
        passwordField.prefWidthProperty().bind(loginCard.widthProperty().multiply(0.75));
        continueButton.prefWidthProperty().bind(loginCard.widthProperty().multiply(0.75));
    }
}
