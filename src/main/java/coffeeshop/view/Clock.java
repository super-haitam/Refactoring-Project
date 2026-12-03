package coffeeshop.view;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.util.Duration;

/**
 * Shows today's date and a ticking time in two labels. Replaces the original thread that
 * looped forever, even after the pane was closed: this one stops when its labels leave the screen.
 */
final class Clock {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM,yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("hh:mm:ss");

    private Clock() {
    }

    static void start(Label date, Label time) {
        date.setText(LocalDate.now().format(DATE));
        time.setText(LocalTime.now().format(TIME));

        Timeline ticker = new Timeline(new KeyFrame(Duration.seconds(1),
                e -> time.setText(LocalTime.now().format(TIME))));
        ticker.setCycleCount(Timeline.INDEFINITE);
        ticker.play();

        // the pane is removed from the window when another menu button is clicked
        time.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                ticker.stop();
            }
        });
    }
}
