package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalFileSystemImageManagerTest {

    @TempDir
    Path tempDir;

    private final LocalFileSystemImageManager manager = new LocalFileSystemImageManager();

    private File createPng(String name, int width, int height) throws IOException {
        File file = tempDir.resolve(name).toFile();
        ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), "png", file);
        return file;
    }

    @Test
    void testLoadImageThrowsWhenFileIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            manager.loadImage(null);
        });
    }

    @Test
    void testLoadImageThrowsWhenFileIsMissing() {
        File file = tempDir.resolve("missing.png").toFile();
        assertThrows(IOException.class, () -> {
            manager.loadImage(file);
        });
    }

    @Test
    void testLoadImageThrowsWhenFileIsDirectory() {
        assertThrows(IOException.class, () -> {
            manager.loadImage(tempDir.toFile());
        });
    }

    @Test
    void testLoadImageThrowsWhenFileIsUnsupported() throws IOException {
        File file = Files.writeString(tempDir.resolve("a.txt"), "text").toFile();
        assertThrows(IOException.class, () -> {
            manager.loadImage(file);
        });
    }

    @Test
    void testLoadImageValid() throws IOException {
        BufferedImage image = manager.loadImage(createPng("a.png", 7, 5));

        assertEquals(7, image.getWidth());
        assertEquals(5, image.getHeight());
    }

    @Test
    void testLoadImagesFromDirectoryThrowsWhenFileIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            manager.loadImagesFromDirectory(null);
        });
    }

    @Test
    void testLoadImagesFromDirectoryThrowsWhenFileIsMissing() {
        File dir = tempDir.resolve("missing").toFile();
        assertThrows(IOException.class, () -> {
            manager.loadImagesFromDirectory(dir);
        });
    }

    @Test
    void testLoadImagesFromDirectoryThrowsWhenFileIsNotDirectory() throws IOException {
        File file = createPng("a.png", 2, 2);
        assertThrows(IOException.class, () -> {
            manager.loadImagesFromDirectory(file);
        });
    }

    @Test
    void testLoadImagesFromDirectoryValid() throws IOException {
        createPng("a.png", 3, 3);
        createPng("b.png", 4, 4);

        List<BufferedImage> images = manager.loadImagesFromDirectory(tempDir.toFile());

        assertEquals(2, images.size());
    }

    @Test
    void testLoadImagesFromEmptyDirectory() throws IOException {
        assertTrue(manager.loadImagesFromDirectory(tempDir.toFile()).isEmpty());
    }

    @Test
    void testLoadImagesFromDirectoryThrowsWhenFileIsInvalid() throws IOException {
        Files.writeString(tempDir.resolve("a.txt"), "text");
        assertThrows(IOException.class, () -> {
            manager.loadImagesFromDirectory(tempDir.toFile());
        });
    }

    @Test
    void testSaveAsciiArtThrowsWhenArgumentsAreNull() {
        File file = tempDir.resolve("a.txt").toFile();
        assertThrows(IllegalArgumentException.class, () -> {
            manager.saveAsciiArt(null, file);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            manager.saveAsciiArt("art", null);
        });
    }

    @Test
    void testSaveAsciiArtFileThrowsWhenFileExists() throws IOException {
        File file = Files.writeString(tempDir.resolve("a.txt"), "old").toFile();

        assertThrows(IOException.class, () -> {
            manager.saveAsciiArt("new", file);
        });
        assertEquals("old", Files.readString(file.toPath()));
    }

    @Test
    void testSaveAsciiArtThrowsWhenParentDirectoryIsMissing() {
        File file = tempDir.resolve("missing").resolve("a.txt").toFile();
        assertThrows(IOException.class, () -> {
            manager.saveAsciiArt("art", file);
        });
    }

    @Test
    void testSaveAsciiArtWritesContent() throws IOException {
        File file = tempDir.resolve("a.txt").toFile();

        manager.saveAsciiArt("#@.\n.@#", file);

        assertEquals("#@.\n.@#", Files.readString(file.toPath()));
    }
}