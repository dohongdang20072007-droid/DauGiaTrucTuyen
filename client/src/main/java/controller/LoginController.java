package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.UserModel;
import service.ApiClient;
import service.RealtimeClient;
import util.AlertUtil;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML private TextField registerUsernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField registerPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private ComboBox<String> roleBox;

    @FXML private TabPane tabPane;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        if (roleBox != null) {
            roleBox.getItems().setAll("BIDDER", "SELLER", "ADMIN");
            roleBox.setValue("BIDDER");
        }

        if (statusLabel != null) {
            statusLabel.setText("");
        }
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showStatus("Please enter username and password.");
            AlertUtil.showError("Login", "Username and password are required.");
            return;
        }

        try {
            UserModel user = ApiClient.getInstance().login(username, password);
            SessionContext.setCurrentUser(user);

            String token = ApiClient.getInstance().getAuthToken();
            RealtimeClient.getInstance().connect(token);

            showStatus("Login successful.");
            navigateToDashboard(user);
        } catch (Exception e) {
            showStatus("Login failed.");
            AlertUtil.showError("Login Failed", e.getMessage());
        }
    }

    @FXML
    private void handleRegister() {
        String username = registerUsernameField.getText() == null
                ? ""
                : registerUsernameField.getText().trim();

        String email = emailField.getText() == null
                ? ""
                : emailField.getText().trim();

        String password = registerPasswordField.getText() == null
                ? ""
                : registerPasswordField.getText();

        String confirmPassword = confirmPasswordField.getText() == null
                ? ""
                : confirmPasswordField.getText();

        String role = roleBox.getValue();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showStatus("Please fill all register fields.");
            AlertUtil.showError("Register", "All fields are required.");
            return;
        }

        if (!isValidEmail(email)) {
            showStatus("Invalid email.");
            AlertUtil.showError("Register", "Please enter a valid email address.");
            return;
        }

        if (password.length() < 6) {
            showStatus("Password is too short.");
            AlertUtil.showError("Register", "Password must be at least 6 characters.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showStatus("Passwords do not match.");
            AlertUtil.showError("Register", "Password and confirm password do not match.");
            return;
        }

        if (role == null || role.isBlank()) {
            showStatus("Please choose a role.");
            AlertUtil.showError("Register", "Role is required.");
            return;
        }

        try {
            ApiClient.getInstance().register(username, password, email, role);

            clearRegisterForm();
            showStatus("Registration successful. Please log in.");
            AlertUtil.showSuccess("Registration successful! Please log in.");

            if (tabPane != null) {
                tabPane.getSelectionModel().select(0);
            }

            usernameField.setText(username);
            passwordField.clear();
        } catch (Exception e) {
            showStatus("Registration failed.");
            AlertUtil.showError("Registration Failed", e.getMessage());
        }
    }

    @FXML
    private void handleGoToRegister() {
        if (tabPane != null) {
            tabPane.getSelectionModel().select(1);
        }
    }

    @FXML
    private void handleGoToLogin() {
        if (tabPane != null) {
            tabPane.getSelectionModel().select(0);
        }
    }

    private void navigateToDashboard(UserModel user) throws Exception {
        String fxml = switch (user.getRole()) {
            case "ADMIN" -> "/fxml/admin-dashboard.fxml";
            case "SELLER" -> "/fxml/seller-dashboard.fxml";
            default -> "/fxml/auction-list.fxml";
        };

        Parent root = FXMLLoader.load(getClass().getResource(fxml));

        Scene scene = new Scene(root, 1200, 760);

        var css = getClass().getResource("/css/style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.setScene(scene);
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.show();
    }

    private void clearRegisterForm() {
        registerUsernameField.clear();
        emailField.clear();
        registerPasswordField.clear();
        confirmPasswordField.clear();

        if (roleBox != null) {
            roleBox.setValue("BIDDER");
        }
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private void showStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }
}