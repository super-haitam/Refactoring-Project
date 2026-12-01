package coffeeshop.domain;


public enum EmployeeCategory {
    ATTENDANT("Attendant"),
    SERVER("Server"),
    WORKER("Worker"),
    COOK("Cook");
    private final String label;
    EmployeeCategory(String label) {
        this.label = label;
    }
    public String label() {
        return label;
    }
    public static EmployeeCategory fromLabel(String label) {
        return Labels.find(values(), EmployeeCategory::label, label, "employee category");
    }
    @Override
    public String toString() {
        return label;
    }
}