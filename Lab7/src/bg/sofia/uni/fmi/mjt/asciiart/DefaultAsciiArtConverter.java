package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.CellRenderer;

import java.awt.image.BufferedImage;

public class DefaultAsciiArtConverter implements AsciiArtConverter {

    private final BrightnessConverter brightnessConverter;
    private final CharacterRamp ramp;
    private final CellRenderer renderer;
    private static final int MAX_BRIGHTNESS = 255;
    private static final int ASPECT_CORRECTION = 2;

    /**
     * @throws IllegalArgumentException if brightnessConverter, ramp, or renderer is null
     */
    public DefaultAsciiArtConverter(BrightnessConverter brightnessConverter,
                                    CharacterRamp ramp,
                                    CellRenderer renderer) {
        if (brightnessConverter == null || ramp == null || renderer == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }

        this.brightnessConverter = brightnessConverter;
        this.ramp = ramp;
        this.renderer = renderer;
    }

    private int averageColor(BufferedImage image, int startX, int startY, int cellWidth, int cellHeight) {
        final int mask = 0xFF;
        final int moveToG = 8;
        final int moveToR = 16;
        int sumR = 0;
        int sumG = 0;
        int sumB = 0;
        for (int x = startX; x < startX + cellWidth; x++) {
            for (int y = startY; y < startY + cellHeight; y++) {
                final int rgb = image.getRGB(x, y);
                sumB += rgb & mask;
                sumG += (rgb >> moveToG) & mask;
                sumR += (rgb >> moveToR) & mask;
            }
        }
        int pixelCount = cellWidth * cellHeight;
        int avgR = sumR / pixelCount;
        int avgG = sumG / pixelCount;
        int avgB = sumB / pixelCount;

        return (avgR << moveToR) | (avgG << moveToG) | avgB;
    }

    private void setColorsAndBrightness(BufferedImage image,
                                   int[][] colors, int[][] brightness,
                                   int rows, int cols,
                                   int cellWidth, int cellHeight) {
        int min = MAX_BRIGHTNESS;
        int max = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                colors[i][j] = averageColor(image, j * cellWidth, i * cellHeight, cellWidth, cellHeight);
                brightness[i][j] = brightnessConverter.brightness(colors[i][j]);
                min = Math.min(min, brightness[i][j]);
                max = Math.max(max, brightness[i][j]);
            }
        }
        stretch(brightness, min, max, rows, cols);
    }

    private void stretch(int[][] brightness, int min, int max, int rows, int cols) {
        if (min != max) {
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    brightness[i][j] = (brightness[i][j] - min) * MAX_BRIGHTNESS / (max - min);
                }
            }
        }
    }

    private StringBuilder render(int[][] colors, int[][] brightness, int rows, int cols) {
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            if (i > 0) {
                output.append('\n');
            }
            for (int j = 0; j < cols; j++) {
                char symbol = ramp.charFor(brightness[i][j]);
                renderer.appendCell(output, symbol, colors[i][j]);
            }
            renderer.endRow(output);
        }
        return output;
    }

    @Override
    public String convert(BufferedImage image, int outputWidth) {
        if (image == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }
        if (outputWidth <= 0) {
            throw new IllegalArgumentException("Output width must be positive");
        }
        int imageWidth = image.getWidth();
        int imageHeight = image.getHeight();
        if (outputWidth > imageWidth) {
            throw new IllegalArgumentException("Output width cannot be larger than the image's width");
        }
        int cellWidth = imageWidth / outputWidth;
        int cellHeight = cellWidth * ASPECT_CORRECTION;
        int cols = imageWidth / cellWidth;
        int rows = imageHeight / cellHeight;

        int[][] colors = new int[rows][cols];
        int[][] brightness = new int[rows][cols];

        setColorsAndBrightness(image, colors, brightness, rows, cols, cellWidth, cellHeight);

        StringBuilder output = render(colors, brightness, rows, cols);
        return output.toString();
    }
}