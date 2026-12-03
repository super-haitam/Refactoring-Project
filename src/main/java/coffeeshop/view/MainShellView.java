package coffeeshop.view;

import coffeeshop.controller.AppController;
import coffeeshop.controller.Screen;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * View for main-shell.fxml: the main window. The side menu buttons ask AppController
 * for a pane; AppController checks the role and puts the pane in mainContent.
 */
public class MainShellView {

    private final AppController app;

    @FXML
    private Label showUsername;
    @FXML
    private Label logintype;
    @FXML
    private VBox mainContent;

    public MainShellView(AppController app) {
        this.app = app;
    }

    @FXML
    private void initialize() {
        app.setShellView(this);
    }

    @FXML
    private void dashboardButtonAction() {
        app.showPane(Screen.DASHBOARD);
    }

    @FXML
    private void FoodMenuButtonAction() {
        app.showPane(Screen.FOOD_MENU);
    }

    @FXML
    private void orderButtonAction() {
        app.showPane(Screen.ORDER);
    }

    @FXML
    private void salesButtonAction() {
        app.showPane(Screen.SALES);
    }

    @FXML
    private void employeeButtonAction() {
        app.showPane(Screen.EMPLOYEES);
    }

    @FXML
    private void settingsButtonAction() {
        app.showPane(Screen.SETTINGS);
    }

    @FXML
    private void signOutButtonAction() {
        app.signOut();
    }

    /** The name and role shown at the top of the side menu. */
    public void showUser(String username, String role) {
        showUsername.setText(" " + username);
        logintype.setText(role);
    }

    /** Replaces the pane on the right. */
    public void setContent(Parent pane) {
        mainContent.getChildren().setAll(pane);
    }
}