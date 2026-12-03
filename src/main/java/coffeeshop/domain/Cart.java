package coffeeshop.domain;

import java.util.Objects;
import java.util.Optional;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * The lines of the order being built, kept in memory instead of the old {@code orderinfo} table.
 *
 * <p>The cart holds at most one {@link CartLine} per product. Its lines and total are observable
 * (JavaFX collections and properties, no UI classes), so the order view binds its table and
 * total label once and every change shows up without extra code.
 */
public final class Cart {

    private final ObservableList<CartLine> lines = FXCollections.observableArrayList();
    private final ObservableList<CartLine> readOnlyLines = FXCollections.unmodifiableObservableList(lines);
    private final ReadOnlyIntegerWrapper total = new ReadOnlyIntegerWrapper(this, "total", 0);

    /**
     * Adds one of {@code product}: a new line with quantity 1, or one more on its existing line.
     */
    public void add(Product product) {
        Objects.requireNonNull(product, "product");
        int index = indexOf(product);
        if (index < 0) {
            lines.add(new CartLine(product, 1));
        } else {
            lines.set(index, lines.get(index).withQuantity(lines.get(index).getQuantity() + 1));
        }
        updateTotal();
    }

    /**
     * Changes the quantity of {@code product} by {@code delta} (the + and - buttons).
     * The line is removed when its quantity drops to 0 or below.
     *
     * @throws IllegalArgumentException if the product is not in the cart
     */
    public void changeQuantity(Product product, int delta) {
        int index = requireIndex(product);
        int newQuantity = lines.get(index).getQuantity() + delta;
        if (newQuantity < 1) {
            lines.remove(index);
        } else {
            lines.set(index, lines.get(index).withQuantity(newQuantity));
        }
        updateTotal();
    }

    /**
     * Removes the line of {@code product}.
     *
     * @throws IllegalArgumentException if the product is not in the cart
     */
    public void remove(Product product) {
        lines.remove(requireIndex(product));
        updateTotal();
    }

    /** Empties the cart. */
    public void clear() {
        lines.clear();
        updateTotal();
    }

    /** The line for {@code product}, if it is in the cart. */
    public Optional<CartLine> lineFor(Product product) {
        int index = indexOf(product);
        return index < 0 ? Optional.empty() : Optional.of(lines.get(index));
    }

    /** Sum of every line's subtotal. */
    public int total() {
        return total.get();
    }

    /** The total, for binding a label. */
    public ReadOnlyIntegerProperty totalProperty() {
        return total.getReadOnlyProperty();
    }

    /** The lines in the order they were added, read-only, for binding a table. */
    public ObservableList<CartLine> getLines() {
        return readOnlyLines;
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    /** Number of lines (different products), not the number of items. */
    public int size() {
        return lines.size();
    }

    /** Number of items: the sum of the quantities. */
    public int itemCount() {
        return lines.stream().mapToInt(CartLine::getQuantity).sum();
    }

    private int indexOf(Product product) {
        if (product == null) {
            return -1;
        }
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).getProduct().equals(product)) {
                return i;
            }
        }
        return -1;
    }

    private int requireIndex(Product product) {
        Objects.requireNonNull(product, "product");
        int index = indexOf(product);
        if (index < 0) {
            throw new IllegalArgumentException("Product is not in the cart: " + product.getId());
        }
        return index;
    }

    private void updateTotal() {
        total.set(lines.stream().mapToInt(CartLine::subtotal).sum());
    }
}
