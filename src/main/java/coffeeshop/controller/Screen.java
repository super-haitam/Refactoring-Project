package coffeeshop.controller;

/**
 * Every screen of the app, with its FXML file and whether only an admin may open it.
 * AppController navigates by Screen instead of loading FXML paths directly, so a file
 * name is written in one place only.
 */
public enum Screen {
    // login window
    LOGIN("login", false),
    SIGN_IN("sign-in", false),
    SIGN_UP("sign-up", false),
    FORGET_PASSWORD("forget-password", false),
    // main window and the panes shown inside it
    MAIN_SHELL("main-shell", false),
    DASHBOARD("dashboard", true),
    ORDER("order", false),
    FOOD_MENU("food-menu", false),
    EMPLOYEES("employees", true),
    SALES("sales", true),
    SETTINGS("settings", false),
    ACCESS_DENIED("access-denied", false);

    private final String fxmlName;
    private final boolean adminOnly;

    Screen(String fxmlName, boolean adminOnly) {
        this.fxmlName = fxmlName;
        this.adminOnly = adminOnly;
    }

    /** Classpath location of this screen's FXML file. */
    public String fxmlPath() {
        return "/coffeeshop/fxml/" + fxmlName + ".fxml";
    }

    /** True if an employee must see the access-denied pane instead of this one. */
    public boolean isAdminOnly() {
        return adminOnly;
    }
}