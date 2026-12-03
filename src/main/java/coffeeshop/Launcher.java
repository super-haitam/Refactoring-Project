package coffeeshop;

/**
 * Starts the app from IntelliJ's Run button. Java refuses to start a main class that
 * extends Application when JavaFX is on the classpath, so this class calls App instead.
 */
public class Launcher {

    public static void main(String[] args) {
        App.main(args);
    }
}