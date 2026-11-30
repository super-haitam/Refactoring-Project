package coffeeshop.controller;

import javafx.stage.Stage;

/**
 * The single controller of the MVC design. Views forward user actions here;
 * it calls the services, keeps the {@link coffeeshop.domain.UserSession},
 * switches between {@link Screen}s and blocks admin-only screens for employees.
 */
public class AppController {

    private final Stage stage;

    public AppController(Stage stage) {
        this.stage = stage;
    }

    /** Shows the first screen. */
    public void start() {
        stage.setTitle("Coffee Shop Management System");
        // TODO: navigate to Screen.SIGN_IN once its FXML and view are in place.
        stage.show();
    }
}
