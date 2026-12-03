package coffeeshop.domain;


public enum Role {
    ADMIN("Admin"),
    EMPLOYEE("Employee");
    private final String label;
    Role(String label) {
        this.label = label;
    }
    public String label() {
        return label;
    }
    public static Role fromLabel(String label) {
        return Labels.find(values(), Role::label, label, "role");
    }
    @Override
    public String toString() {
        return label;
    }
}
