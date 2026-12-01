package coffeeshop.domain;

import java.util.Objects;


public final class Product {
    private final String id;
    private final String name;
    private final int price;
    private final ProductType type;
    private final byte[] imageBytes;
    public Product(String id, String name, int price, ProductType type, byte[] imageBytes) {
        this.id = Checks.requireText(id, "Product ID");
        this.name = Checks.requireText(name, "Product name");
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative: " + price);
        }
        this.price = price;
        this.type = Objects.requireNonNull(type, "Product type");
        this.imageBytes = imageBytes == null ? null : imageBytes.clone();
    }
    //A product without an image
    public Product(String id, String name, int price, ProductType type) {
        this(id, name, price, type, null);
    }
    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public int getPrice() {
        return price;
    }

    public ProductType getType() {
        return type;
    }
    public byte[] getImageBytes() {
        return imageBytes == null ? null : imageBytes.clone();
    }
    public boolean hasImage() {
        return imageBytes != null && imageBytes.length > 0;
    }
    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Product other && id.equals(other.id));
    }
    @Override
    public int hashCode() {
        return id.hashCode();
    }
    @Override
    public String toString() {
        return "Product[" + id + ", " + name + ", " + price + ", " + type
                + ", image=" + (imageBytes == null ? "none" : imageBytes.length + " bytes") + "]";
    }
}
