package coffeeshop.view;

import coffeeshop.controller.AppController;
import coffeeshop.controller.Screen;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class LoginView {

    private static final double LEFT = 20;
    private static final double RIGHT = 420;

    private final AppController app;

    @FXML
    private VBox vbox;

    public LoginView(AppController app) {
        this.app = app;
    }

    @FXML
    private void initialize() {
        app.setLoginView(this);
        app.showLoginForm(Screen.SIGN_IN);
    }

    @FXML
    private void signInButtonAction() {
        app.showLoginForm(Screen.SIGN_IN);
    }

    @FXML
    private void signUpButtonAction() {
        app.showLoginForm(Screen.SIGN_UP);
    }

    public void showForm(Parent form, boolean onTheRight) {
        TranslateTransition slide = new TranslateTransition(Duration.seconds(0.6), vbox);
        slide.setToX(onTheRight ? RIGHT : LEFT);
        slide.setOnFinished(e -> vbox.getChildren().setAll(form));
        slide.play();
    }
}