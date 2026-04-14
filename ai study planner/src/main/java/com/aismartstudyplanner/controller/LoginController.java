package com.aismartstudyplanner.controller;

import com.aismartstudyplanner.model.StudentUser;
import com.aismartstudyplanner.service.UserService;
import com.aismartstudyplanner.utils.UserPreferences;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class LoginController {
    @FXML
    private Button loginTabButton;
    @FXML
    private Button registerTabButton;
    @FXML
    private VBox loginPane;
    @FXML
    private VBox registerPane;
    @FXML
    private TextField loginEmailField;
    @FXML
    private PasswordField loginPasswordField;
    @FXML
    private TextField loginPasswordVisibleField;
    @FXML
    private Button loginShowPasswordBtn;
    @FXML
    private TextField registerNameField;
    @FXML
    private TextField registerEmailField;
    @FXML
    private PasswordField registerPasswordField;
    @FXML
    private TextField registerPasswordVisibleField;
    @FXML
    private Button registerShowPasswordBtn;
    @FXML
    private Label notificationLabel;

    private final UserService userService = new UserService();

    @FXML
    private void loginAction(MouseEvent event) {
        String email = loginEmailField.getText().trim();
        String password = getLoginPassword().trim();
        if (email.isEmpty() || password.isEmpty()) {
            notificationLabel.setText("Email and password are required.");
            return;
        }

        Optional<StudentUser> authenticated = userService.authenticate(email, password);
        if (authenticated.isPresent()) {
            SessionContext.setCurrentUser(authenticated.get());
            UserPreferences.saveCurrentUserId(authenticated.get().getId());
            navigateToDashboard();
        } else {
            notificationLabel.setText("Invalid credentials. Please try again.");
        }
    }

    @FXML
    private void registerAction(MouseEvent event) {
        String name = registerNameField.getText().trim();
        String email = registerEmailField.getText().trim();
        String password = getRegisterPassword().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            notificationLabel.setText("All registration fields are required.");
            return;
        }

        Optional<StudentUser> registered = userService.register(name, email, password);
        if (registered.isPresent()) {
            // Auto-login after successful registration
            SessionContext.setCurrentUser(registered.get());
            UserPreferences.saveCurrentUserId(registered.get().getId());
            navigateToDashboard();
        } else {
            notificationLabel.setText("Unable to register. Email may already be in use.");
        }
    }

    private void showRegistrationSuccessDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Registration Successful");
        alert.setHeaderText("Welcome to AI Smart Study Planner!");
        alert.setContentText("Your account has been created successfully.\n\nPlease log in with your credentials to get started.");
        alert.showAndWait();
    }

    @FXML
    private void toggleLoginPasswordVisibility() {
        if (loginPasswordField.isVisible()) {
            loginPasswordVisibleField.setText(loginPasswordField.getText());
            loginPasswordField.setVisible(false);
            loginPasswordField.setManaged(false);
            loginPasswordVisibleField.setVisible(true);
            loginPasswordVisibleField.setManaged(true);
            loginShowPasswordBtn.setText("Hide");
        } else {
            loginPasswordField.setText(loginPasswordVisibleField.getText());
            loginPasswordVisibleField.setVisible(false);
            loginPasswordVisibleField.setManaged(false);
            loginPasswordField.setVisible(true);
            loginPasswordField.setManaged(true);
            loginShowPasswordBtn.setText("Show");
        }
    }

    @FXML
    private void toggleRegisterPasswordVisibility() {
        if (registerPasswordField.isVisible()) {
            registerPasswordVisibleField.setText(registerPasswordField.getText());
            registerPasswordField.setVisible(false);
            registerPasswordField.setManaged(false);
            registerPasswordVisibleField.setVisible(true);
            registerPasswordVisibleField.setManaged(true);
            registerShowPasswordBtn.setText("Hide");
        } else {
            registerPasswordField.setText(registerPasswordVisibleField.getText());
            registerPasswordVisibleField.setVisible(false);
            registerPasswordVisibleField.setManaged(false);
            registerPasswordField.setVisible(true);
            registerPasswordField.setManaged(true);
            registerShowPasswordBtn.setText("Show");
        }
    }

    private String getLoginPassword() {
        if (loginPasswordField.isVisible()) {
            return loginPasswordField.getText();
        } else if (loginPasswordVisibleField != null) {
            return loginPasswordVisibleField.getText();
        }
        return "";
    }

    private String getRegisterPassword() {
        if (registerPasswordField.isVisible()) {
            return registerPasswordField.getText();
        } else if (registerPasswordVisibleField != null) {
            return registerPasswordVisibleField.getText();
        }
        return "";
    }

    @FXML
    private void showLoginPane() {
        loginPane.setVisible(true);
        loginPane.setManaged(true);
        registerPane.setVisible(false);
        registerPane.setManaged(false);
        loginTabButton.getStyleClass().remove("secondary-button");
        loginTabButton.getStyleClass().add("primary-button");
        registerTabButton.getStyleClass().remove("primary-button");
        registerTabButton.getStyleClass().add("secondary-button");
    }

    @FXML
    private void showRegisterPane() {
        registerPane.setVisible(true);
        registerPane.setManaged(true);
        loginPane.setVisible(false);
        loginPane.setManaged(false);
        registerTabButton.getStyleClass().remove("secondary-button");
        registerTabButton.getStyleClass().add("primary-button");
        loginTabButton.getStyleClass().remove("primary-button");
        loginTabButton.getStyleClass().add("secondary-button");
    }

    private void navigateToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/fxml/dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) loginEmailField.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/ui/css/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("AI Smart Study Planner");
        } catch (IOException e) {
            notificationLabel.setText("Unable to load dashboard.");
            e.printStackTrace();
        }
    }
}
