package coffeeshop.image;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import javafx.application.Platform;
import javafx.scene.image.Image;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Both adapters, with a small picture made in the test. JavaFX can only decode images once
 * its toolkit is started, so the tests that build an {@link Image} start it first, and are
 * skipped (not failed) on a machine with no screen, such as a CI server.
 */
class ImageAdapterTest {

    private static boolean javafxReady;
    private static byte[] png;

    @TempDir
    Path dir;

    @BeforeAll
    static void setUp() throws IOException {
        png = makePng(40, 20);
        try {
            Platform.startup(() -> { });
            javafxReady = true;
        } catch (IllegalStateException alreadyStarted) {
            javafxReady = true;
        } catch (RuntimeException | Error noScreen) {
            javafxReady = false;
        }
    }

    @Test
    void storedBytesBecomeAnImageScaledToFit() {
        assumeTrue(javafxReady, "no screen for JavaFX");
        Image image = new StoredImageAdapter(png).toFxImage(150, 100);
        assertFalse(image.isError());
        assertEquals(150, image.getWidth(), 0.5);   // 40 x 20 scaled to fit 150 x 100,
        assertEquals(75, image.getHeight(), 0.5);   // proportions kept
    }

    @Test
    void missingOrBrokenBytesGiveAPlaceholderInsteadOfCrashing() {
        assumeTrue(javafxReady, "no screen for JavaFX");
        assertFalse(new StoredImageAdapter(null).toFxImage(150, 100).isError());
        assertFalse(new StoredImageAdapter(new byte[0]).toFxImage(150, 100).isError());
        assertFalse(new StoredImageAdapter(new byte[] {1, 2, 3}).toFxImage(150, 100).isError());
    }

    @Test
    void chosenFileGivesAPreview() throws IOException {
        assumeTrue(javafxReady, "no screen for JavaFX");
        File file = dir.resolve("latte.png").toFile();
        Files.write(file.toPath(), png);
        assertFalse(new FileImageAdapter(file).toFxImage(150, 100).isError());
    }

    @Test
    void chosenFileGivesItsBytesForTheDatabase() throws IOException {
        File file = dir.resolve("latte.png").toFile();
        Files.write(file.toPath(), png);
        assertArrayEquals(png, new FileImageAdapter(file).readBytes());
    }

    @Test
    void unreadableFileIsReported() {
        FileImageAdapter adapter = new FileImageAdapter(dir.resolve("missing.png").toFile());
        assertThrows(UncheckedIOException.class, adapter::readBytes);
    }

    /** A plain red PNG of the given size, as bytes. */
    private static byte[] makePng(int width, int height) throws IOException {
        BufferedImage picture = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                picture.setRGB(x, y, 0xCC3333);
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(picture, "png", out);
        return out.toByteArray();
    }
}