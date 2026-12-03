package coffeeshop.view;

import coffeeshop.controller.AppController;
import coffeeshop.domain.AccountProfile;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * View for settings.fxml: the signed-in user's name, email and phone, and a
 * password change.
 */
public class SettingsView {

    private final AppController app;

    @FXML
    private Label showUsername;
    @FXML
    private TextField userName;
    @FXML
    private TextField userEmail;
    @FXML
    private TextField userPhone;
    @FXML
    private TextField oldPassword;
    @FXML
    private TextField newPassword;
    @FXML
    private TextField confirmNewPassword;
    @FXML
    private Label success;

    public SettingsView(AppController app) {
        this.app = app;
    }

    @FXML
    private void initialize() {
        app.loadSettings(this);
    }

    @FXML
    private void updateButtonAction() {
        app.updateProfile(this);
    }

    @FXML
    private void saveButtonAction() {
        app.changePassword(this);
    }

    @FXML
    private void clearButtonAction() {
        userName.clear();
        userEmail.clear();
        userPhone.clear();
    }

    @FXML
    private void passClearButtonAction() {
        clearPasswords();
    }

    // ---- what AppController reads ----

    public String getName() {
        return userName.getText();
    }

    public String getEmail() {
        return userEmail.getText();
    }

    public String getPhone() {
        return userPhone.getText();
    }

    public String getOldPassword() {
        return oldPassword.getText();
    }

    public String getNewPassword() {
        return newPassword.getText();
    }

    public String getConfirmPassword() {
        return confirmNewPassword.getText();
    }

    // ---- what AppController shows ----

    public void showProfile(AccountProfile profile) {
        showUsername.setText(profile.getUsername());
        userName.setText(profile.getName());
        userEmail.setText(profile.getEmail());
        userPhone.setText(profile.getPhone());
    }

    public void clearPasswords() {
        oldPassword.clear();
        newPassword.clear();
        confirmNewPassword.clear();
    }

    public void showMessage(String message) {
        success.setText(message);
    }
}