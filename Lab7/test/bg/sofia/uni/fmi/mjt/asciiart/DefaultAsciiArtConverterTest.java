package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.CellRenderer;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyChar;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DefaultAsciiArtConverterTest {

    private static final int RED = 0xFF0000;
    private static final int BLUE = 0x0000FF;

    private final BrightnessConverter brightnessConverter = mock(BrightnessConverter.class);
    private final CharacterRamp ramp = mock(CharacterRamp.class);
    private final CellRenderer renderer = mock(CellRenderer.class);

    private DefaultAsciiArtConverter converter() {
        doAnswer(inv -> {
            StringBuilder sb = inv.getArgument(0);
            sb.append((char) inv.getArgument(1));
            return null;
        }).when(renderer).appendCell(any(StringBuilder.class), anyChar(), anyInt());

        return new DefaultAsciiArtConverter(brightnessConverter, ramp, renderer);
    }

    private static BufferedImage image(int width, int height, int rgb) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                image.setRGB(x, y, rgb);
            }
        }
        return image;
    }

    @Test
    void testConstructorThrowsWhenArgumentsAreNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DefaultAsciiArtConverter(null, ramp, renderer);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new DefaultAsciiArtConverter(brightnessConverter, null, renderer);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new DefaultAsciiArtConverter(brightnessConverter, ramp, null);
        });
    }

    @Test
    void testConvertThrowsWhenImageIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            converter().convert(null, 1);
        });
    }

    @Test
    void testConvertThrowsWhenWidthIsNotPositive() {
        BufferedImage image = image(4, 4, RED);
        assertThrows(IllegalArgumentException.class, () -> {
            converter().convert(image, 0);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            converter().convert(image, -1);
        });
    }

    @Test
    void testConvertThrowsWhenWidthIsLargerThanImage() {
        assertThrows(IllegalArgumentException.class, () -> {
            converter().convert(image(4, 4, RED), 5);
        });
    }

    @Test
    void testConvertUsesAverageColor() {
        BufferedImage image = image(2, 4, 0);
        image.setRGB(0, 0, 0x640000);
        image.setRGB(1, 0, 0xC80000);
        when(brightnessConverter.brightness(anyInt())).thenReturn(1);
        when(ramp.charFor(anyInt())).thenReturn('a');

        converter().convert(image, 1);

        verify(brightnessConverter).brightness(0x250000);
    }

    @Test
    void testConvertStretchesBrightness() {
        BufferedImage image = image(2, 8, RED);
        for (int x = 0; x < 2; x++) {
            for (int y = 4; y < 8; y++) {
                image.setRGB(x, y, BLUE);
            }
        }
        when(brightnessConverter.brightness(RED)).thenReturn(50);
        when(brightnessConverter.brightness(BLUE)).thenReturn(150);
        when(ramp.charFor(0)).thenReturn('.');
        when(ramp.charFor(255)).thenReturn('#');

        assertEquals(".\n#", converter().convert(image, 1));
    }

    @Test
    void testEqualBrightnessIsNotStretched() {
        when(brightnessConverter.brightness(RED)).thenReturn(100);
        when(ramp.charFor(100)).thenReturn('o');

        assertEquals("o\no", converter().convert(image(2, 8, RED), 1));
    }

    @Test
    void testConvertCallsEndRowForEachRow() {
        when(brightnessConverter.brightness(anyInt())).thenReturn(1);
        when(ramp.charFor(anyInt())).thenReturn('a');

        converter().convert(image(2, 12, RED), 1);

        verify(renderer, times(3)).endRow(any(StringBuilder.class));
    }

    @Test
    void testConvertTooShortImageReturnsEmptyString() {
        assertEquals("", converter().convert(image(2, 3, RED), 1));
    }
}