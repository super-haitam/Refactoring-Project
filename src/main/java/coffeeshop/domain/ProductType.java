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

    /** The text shown to the user and stored in the database. */
    public String label() {
        return label;
    }

    /**
     * Finds the constant for a label as stored in the database or chosen in a form.
     * Case and surrounding spaces are ignored.
     *
     * @throws IllegalArgumentException if no constant has this label
     */
    public static ProductType fromLabel(String label) {
        return Labels.find(values(), ProductType::label, label, "product type");
    }

    /** Returns the label, so combo boxes and tables show it without a converter. */
    @Override
    public String toString() {
        return label;
    }
}