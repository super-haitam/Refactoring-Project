package coffeeshop.controller;

/**
 * Every screen/pane of the app and the FXML file that defines it.
 * {@link AppController} navigates by Screen instead of loading FXML paths directly.
 */
public enum Screen {
    SIGN_IN("sign-in"),
    SIGN_UP("sign-up"),
    LOGIN("login"),
    FORGET_PASSWORD("forget-password"),
    MAIN_SHELL("main-shell"),
    CUSTOMER_DASHBOARD("customer-dashboard"),
    DASHBOARD("dashboard"),
    EMPLOYEES("employees"),
    FOOD_MENU("food-menu"),
    ORDER("order"),
    SALES("sales"),
    SETTINGS("settings"),
    MESSAGE("message"),
    ACCESS_DENIED("access-denied");

    private final String fxmlName;

    Screen(String fxmlName) {
        this.fxmlName = fxmlName;
    }

    /** Classpath location of this screen's FXML file. */
    public String fxmlPath() {
        return "/coffeeshop/fxml/" + fxmlName + ".fxml";
    }
}
