package coffeeshop.controller;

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

    public String fxmlPath() {
        return "/coffeeshop/fxml/" + fxmlName + ".fxml";
    }

    public boolean isAdminOnly() {
        return adminOnly;
    }
}