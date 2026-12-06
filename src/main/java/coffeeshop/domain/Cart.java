package coffeeshop.domain;

import java.util.Objects;
import java.util.Optional;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public final class Cart {

    private final ObservableList<CartLine> lines = FXCollections.observableArrayList();
    private final ObservableList<CartLine> readOnlyLines = FXCollections.unmodifiableObservableList(lines);
    private final ReadOnlyIntegerWrapper total = new ReadOnlyIntegerWrapper(this, "total", 0);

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

    public void remove(Product product) {
        lines.remove(requireIndex(product));
        updateTotal();
    }

    public void clear() {
        lines.clear();
        updateTotal();
    }

    public Optional<CartLine> lineFor(Product product) {
        int index = indexOf(product);
        return index < 0 ? Optional.empty() : Optional.of(lines.get(index));
    }

    public int total() {
        return total.get();
    }

    public ReadOnlyIntegerProperty totalProperty() {
        return total.getReadOnlyProperty();
    }

    public ObservableList<CartLine> getLines() {
        return readOnlyLines;
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public int size() {
        return lines.size();
    }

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
