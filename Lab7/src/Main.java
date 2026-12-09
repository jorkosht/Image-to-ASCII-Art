import bg.sofia.uni.fmi.mjt.asciiart.AsciiArtConverter;
import bg.sofia.uni.fmi.mjt.asciiart.DefaultAsciiArtConverter;
import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.brightness.LuminanceBrightness;
import bg.sofia.uni.fmi.mjt.asciiart.filesystem.FileSystemImageManager;
import bg.sofia.uni.fmi.mjt.asciiart.filesystem.LocalFileSystemImageManager;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.DensityRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.AnsiColorCellRenderer;
import bg.sofia.uni.fmi.mjt.asciiart.render.PlainCellRenderer;

import java.awt.image.BufferedImage;

void main() throws IOException {

    FileSystemImageManager fsImageManager = new LocalFileSystemImageManager();

    BufferedImage logoImage = fsImageManager.loadImage(new File("vi-logo.png"));
    BufferedImage carImage = fsImageManager.loadImage(new File("car.png"));

    BrightnessConverter brightness = new LuminanceBrightness();
    CharacterRamp ramp = new DensityRamp();
/*
    new File("vi-logo.txt").delete();

    AsciiArtConverter plain = new DefaultAsciiArtConverter(brightness, ramp, new PlainCellRenderer());
    String asciiArt = plain.convert(image, 100);
    System.out.println(asciiArt);
    fsImageManager.saveAsciiArt(asciiArt, new File("vi-logo.txt"));
*/
    new File("vi-logo-color.txt").delete();

    AsciiArtConverter logoColor = new DefaultAsciiArtConverter(brightness, ramp, new AnsiColorCellRenderer());
    String coloredLogo = logoColor.convert(logoImage, 100);
    fsImageManager.saveAsciiArt(coloredLogo, new File("vi-logo-color.txt"));
    System.out.println(coloredLogo);

    new File("car-color.txt").delete();

    AsciiArtConverter carColor = new DefaultAsciiArtConverter(brightness, ramp, new AnsiColorCellRenderer());
    String coloredCar = carColor.convert(carImage, 100);
    fsImageManager.saveAsciiArt(coloredCar, new File("car-color.txt"));
    System.out.println(coloredCar);

}
