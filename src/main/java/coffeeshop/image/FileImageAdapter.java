package coffeeshop.image;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.Objects;

import javafx.scene.image.Image;

/**
 * Adapter pattern, an <b>Adapter</b>: makes an image file chosen with the FileChooser
 * usable as a {@link ProductImage} (for the preview), and gives its bytes to save in the
 * database ({@link #readBytes()}).
 *
 * <p>Replaces the file preview code and the {@code FileInputStream} passed to
 * {@code setBlob} in the old food menu controller.
 */
public final class FileImageAdapter implements ProductImage {

    /** The adaptee: the file the user chose. */
    private final File file;

    /**
     * @throws NullPointerException if file is null
     */
    public FileImageAdapter(File file) {
        this.file = Objects.requireNonNull(file, "file");
    }

    @Override
    public Image toFxImage(double width, double height) {
        Image image = new Image(file.toURI().toString(), width, height, true, true);
        return image.isError() ? StoredImageAdapter.placeholder(width, height) : image;
    }

    /**
     * The file's contents, ready for {@link coffeeshop.domain.Product} and the database.
     *
     * @throws UncheckedIOException if the file cannot be read
     */
    public byte[] readBytes() {
        try {
            return Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read image " + file.getName(), e);
        }
    }
}
