package coffeeshop.domain;

import java.util.Objects;

public final class CartLine {

    private final Product product;
    private final int quantity;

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

    public String getProductId() {
        return product.getId();
    }

    public String getProductName() {
        return product.getName();
    }

    public int getUnitPrice() {
        return product.getPrice();
    }

    public int subtotal() {
        return product.getPrice() * quantity;
    }

    public int getSubtotal() {
        return subtotal();
    }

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