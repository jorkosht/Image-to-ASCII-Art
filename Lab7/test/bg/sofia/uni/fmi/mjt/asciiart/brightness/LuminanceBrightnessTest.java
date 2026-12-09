package bg.sofia.uni.fmi.mjt.asciiart.brightness;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LuminanceBrightnessTest {
    LuminanceBrightness br = new LuminanceBrightness();

    @Test
    void testBlackBrightnessIsZero() {
        assertEquals(0, br.brightness(0x000000));
    }

    @Test
    void testWhiteBrightnessIs255() {
        assertEquals(255, br.brightness(0xFFFFFF));
    }

    @Test
    void testRedBrightnessIs76() {
        assertEquals(76, br.brightness(0xFF0000));
    }

    @Test
    void testGreenBrightnessIs150() {
        assertEquals(150, br.brightness(0x00FF00));
    }

    @Test
    void testBlueBrightnessIs29() {
        assertEquals(29, br.brightness(0x0000FF));
    }
}