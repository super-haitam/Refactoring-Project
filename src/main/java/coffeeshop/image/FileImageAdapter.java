package coffeeshop.image;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.Objects;

import javafx.scene.image.Image;

public final class FileImageAdapter implements ProductImage {

    private final File file;

    public FileImageAdapter(File file) {
        this.file = Objects.requireNonNull(file, "file");
    }

    @Override
    public Image toFxImage(double width, double height) {
        Image image = new Image(file.toURI().toString(), width, height, true, true);
        return image.isError() ? StoredImageAdapter.placeholder(width, height) : image;
    }

    public byte[] readBytes() {
        try {
            return Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read image " + file.getName(), e);
        }
    }
}
