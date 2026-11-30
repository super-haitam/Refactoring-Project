package coffeeshop;

import coffeeshop.controller.AppController;
import javafx.application.Application;
import javafx.stage.Stage;

/** JavaFX entry point. Hands the window to {@link AppController}. */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        new AppController(stage).start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
