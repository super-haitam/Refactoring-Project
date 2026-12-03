package coffeeshop.image;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

/**
 * Adapter pattern, an <b>Adapter</b>: makes the image bytes stored in the database
 * (the {@code ProductImage} blob, kept in {@link coffeeshop.domain.Product#getImageBytes()})
 * usable as a {@link ProductImage}.
 *
 * <p>Replaces the Blob, {@code ImageIO.read}, {@code SwingFXUtils.toFXImage} code that was
 * copied in the food menu and order controllers. A product with no image, or bytes that are
 * not a picture, shows a placeholder instead of crashing the whole table.
 */
public final class StoredImageAdapter implements ProductImage {

    private static final String PLACEHOLDER = "/coffeeshop/images/placeholder.png";

    /** The adaptee: raw bytes from the database, possibly null. */
    private final byte[] bytes;

    public StoredImageAdapter(byte[] bytes) {
        this.bytes = bytes;
    }

    @Override
    public Image toFxImage(double width, double height) {
        if (bytes == null || bytes.length == 0) {
            return placeholder(width, height);
        }
        Image image = new Image(new ByteArrayInputStream(bytes), width, height, true, true);
        return image.isError() ? placeholder(width, height) : image;
    }

    /**
     * {@code placeholder.png} from the resources if it is there, else an empty (transparent)
     * image of the asked size, so a missing file never breaks the table.
     */
    static Image placeholder(double width, double height) {
        InputStream in = StoredImageAdapter.class.getResourceAsStream(PLACEHOLDER);
        if (in != null) {
            Image image = new Image(in, width, height, true, true);
            if (!image.isError()) {
                return image;
            }
        }
        return new WritableImage(Math.max(1, (int) width), Math.max(1, (int) height));
    }
}
