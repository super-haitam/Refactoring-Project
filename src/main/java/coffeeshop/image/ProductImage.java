package coffeeshop.image;

import javafx.scene.image.Image;

/**
 * Adapter pattern, the <b>Target</b>: the one thing the views need from a product image,
 * whatever it comes from (bytes stored in MySQL, or a file the user just chose).
 */
public interface ProductImage {

    /**
     * The image as JavaFX shows it, scaled to fit {@code width} x {@code height}
     * with its proportions kept.
     */
    Image toFxImage(double width, double height);
}