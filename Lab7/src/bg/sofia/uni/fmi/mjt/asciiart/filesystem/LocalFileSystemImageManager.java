package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class LocalFileSystemImageManager implements FileSystemImageManager {
    @Override
    public BufferedImage loadImage(File imageFile) throws IOException {
        if (imageFile == null) {
            throw new IllegalArgumentException("The file cannot be null");
        }
        if (!imageFile.exists() || !imageFile.isFile()) {
            throw new IOException("File is not valid or doesn't exists");
        }

        BufferedImage image = ImageIO.read(imageFile);
        if (image == null) {
            throw new IOException("Unsupported file");
        }

        return image;
    }

    @Override
    public List<BufferedImage> loadImagesFromDirectory(File imagesDirectory) throws IOException {
        if (imagesDirectory == null) {
            throw new IllegalArgumentException("The directory cannot be null");
        }
        if (!imagesDirectory.exists() || !imagesDirectory.isDirectory()) {
            throw new IOException("Directory is not valid or doesn't exists");
        }

        List<BufferedImage> loadedImages = new ArrayList<>();
        File[] images = imagesDirectory.listFiles();
        if (images == null) {
            throw new IOException("Directory cannot be read");
        }

        for (File image : images) {
            loadedImages.add(loadImage(image));
        }
        return loadedImages;
    }

    @Override
    public void saveAsciiArt(String asciiArt, File textFile) throws IOException {
        if (asciiArt == null || textFile == null) {
            throw new IllegalArgumentException("The art and file cannot be null");
        }
        if (textFile.exists()) {
            throw new IOException("File already exists");
        }
        File parent = textFile.getParentFile();
        if (parent != null
            && (!parent.exists()
            || !parent.isDirectory())) {
            throw new IOException("Directory doesn't exist");
        }
        Files.writeString(textFile.toPath(), asciiArt,
                StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
    }
}
