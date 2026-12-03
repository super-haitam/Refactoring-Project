package coffeeshop.view;

import coffeeshop.controller.AppController;
import coffeeshop.domain.Role;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;

/**
 * View for forget-password.fxml: sets a new password when username and PIN match.
 * Opened in its own window.
 */
public class ForgetPasswordView {

    private final AppController app;

    @FXML
    private ToggleButton loginAdmin;
    @FXML
    private ToggleButton loginEmployee;
    @FXML
    private TextField username;
    @FXML
    private TextField pin;
    @FXML
    private TextField newPassword;
    @FXML
    private TextField confirmNewPassword;
    @FXML
    private Label showStatus;

    public ForgetPasswordView(AppController app) {
        this.app = app;
    }

    @FXML
    private void saveButtonAction() {
        app.resetPassword(this);
    }

    @FXML
    private void clearButtonAction() {
        username.clear();
        pin.clear();
        newPassword.clear();
        confirmNewPassword.clear();
        showStatus.setText("");
    }

    public Role getSelectedRole() {
        return RoleToggles.selected(loginAdmin, loginEmployee);
    }

    public String getUsername() {
        return username.getText();
    }

    public String getPin() {
        return pin.getText();
    }

    public String getNewPassword() {
        return newPassword.getText();
    }

    public String getConfirmPassword() {
        return confirmNewPassword.getText();
    }

    public void showStatus(String message) {
        showStatus.setText(message);
    }
}