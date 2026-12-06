package coffeeshop.image;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

public final class StoredImageAdapter implements ProductImage {

    private static final String PLACEHOLDER = "/coffeeshop/images/placeholder.png";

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
