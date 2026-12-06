package coffeeshop.view;

import coffeeshop.controller.AppController;
import coffeeshop.domain.Role;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;

public class SignInView {

    private final AppController app;

    @FXML
    private ToggleButton loginAdmin;
    @FXML
    private ToggleButton loginEmployee;
    @FXML
    private TextField username;
    @FXML
    private TextField password;
    @FXML
    private Label wrongCredential;

    public SignInView(AppController app) {
        this.app = app;
    }

    @FXML
    private void signInButtonAction() {
        app.signIn(this);
    }

    @FXML
    private void forgetPasswordAction() {
        app.openForgetPassword();
    }

    public Role getSelectedRole() {
        return RoleToggles.selected(loginAdmin, loginEmployee);
    }

    public String getUsername() {
        return username.getText();
    }

    public String getPassword() {
        return password.getText();
    }

    public void clearPassword() {
        password.clear();
    }

    public void clearFields() {
        username.clear();
        password.clear();
        wrongCredential.setText("");
    }

    public void showError(String message) {
        wrongCredential.setText(message);
    }
}