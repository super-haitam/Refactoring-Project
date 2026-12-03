package coffeeshop.domain;

/**
 * Category of a {@link Product}, stored as its label in the {@code ProductType} column of {@code allfoodmenu}.
 * Labels are the items of the food menu combo box in the original app.
 */
public enum ProductType {
    COFFEE("Coffee"),
    LIGHT_SNACKS("Light Snacks"),
    SANDWICHES("Sandwiches"),
    MUFFINS("Muffins"),
    FRUIT("Fruit"),
    PASTRIES("Pastries");
    private final String label;
    ProductType(String label) {
        this.label = label;
    }
    public String label() {
        return label;
    }
    public static ProductType fromLabel(String label) {
        return Labels.find(values(), ProductType::label, label, "product type");
    }
    @Override
    public String toString() {
        return label;
    }
}