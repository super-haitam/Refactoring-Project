package coffeeshop.domain;

import java.util.Objects;

/**
 * A menu item (table {@code allfoodmenu}): id, name, price, {@link ProductType} and image.
 *
 * <p>The image is kept as the raw bytes stored in the database, so this class has no JavaFX
 * or Swing in it; the {@code image} adapters turn the bytes into something a view can show.
 * Two products are equal when they have the same id.
 */
public final class Product {

    private final String id;
    private final String name;
    private final int price;
    private final ProductType type;
    private final byte[] imageBytes;

    /**
     * @param price      price in whole currency units, as in the original app
     * @param imageBytes image file contents, or {@code null} when the product has no image
     * @throws IllegalArgumentException if id or name is blank or price is negative
     * @throws NullPointerException     if type is null
     */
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

    /** A product without an image. */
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

    /** A copy of the image bytes, or {@code null} if the product has no image. */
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