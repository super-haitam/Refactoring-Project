package coffeeshop.domain;

import java.util.Objects;

/**
 * One product in the {@link Cart} with its quantity. Replaces a row of the old {@code orderinfo} table.
 *
 * <p>A line is immutable: the cart replaces it with {@link #withQuantity(int)} when the quantity
 * changes, so a JavaFX table bound to the cart's list sees the change.
 */
public final class CartLine {

    private final Product product;
    private final int quantity;

    /**
     * @throws IllegalArgumentException if quantity is less than 1
     */
    public CartLine(Product product, int quantity) {
        this.product = Objects.requireNonNull(product, "product");
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1: " + quantity);
        }
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    /** Product ID, for the cart table's ID column. */
    public String getProductId() {
        return product.getId();
    }

    /** Product name, for the cart table's name column. */
    public String getProductName() {
        return product.getName();
    }

    /** Price of one item. */
    public int getUnitPrice() {
        return product.getPrice();
    }

    /** Unit price times quantity: the "price" the old orderinfo table stored for the line. */
    public int subtotal() {
        return product.getPrice() * quantity;
    }

    /** Same as {@link #subtotal()}, as a getter for a table column. */
    public int getSubtotal() {
        return subtotal();
    }

    /** A copy of this line with another quantity. */
    public CartLine withQuantity(int newQuantity) {
        return new CartLine(product, newQuantity);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof CartLine other
                && product.equals(other.product) && quantity == other.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(product, quantity);
    }

    @Override
    public String toString() {
        return "CartLine[" + product.getId() + " x" + quantity + " = " + subtotal() + "]";
    }
}