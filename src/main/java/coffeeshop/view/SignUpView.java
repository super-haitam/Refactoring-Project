package coffeeshop.view;

import coffeeshop.controller.AppController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;

/**
 * View for sign-up.fxml. Only employee accounts can be created here, as in the original.
 */
public class SignUpView {

    private final AppController app;

    @FXML
    private ToggleButton loginEmployee;
    @FXML
    private TextField name;
    @FXML
    private TextField email;
    @FXML
    private TextField phone;
    @FXML
    private TextField username;
    @FXML
    private TextField password;
    @FXML
    private TextField pin;
    @FXML
    private Label addedSuccess;

    public SignUpView(AppController app) {
        this.app = app;
    }

    @FXML
    private void signUpButtonAction() {
        app.signUp(this);
    }

    @FXML
    private void clearButtonAction() {
        clearFields();
        addedSuccess.setText("");
    }

    public boolean isEmployeeSelected() {
        return loginEmployee.isSelected();
    }

    public String getName() {
        return name.getText();
    }

    public String getEmail() {
        return email.getText();
    }

    public String getPhone() {
        return phone.getText();
    }

    public String getUsername() {
        return username.getText();
    }

    public String getPassword() {
        return password.getText();
    }

    public String getPin() {
        return pin.getText();
    }

    public void clearFields() {
        name.clear();
        email.clear();
        phone.clear();
        username.clear();
        password.clear();
        pin.clear();
    }

    public void showMessage(String message) {
        addedSuccess.setText(message);
    }
}