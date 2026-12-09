package bg.sofia.uni.fmi.mjt.asciiart.ramp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DensityRampTest {
    DensityRamp ramp = new DensityRamp();
    DensityRamp inverted = new DensityRamp(true);
    @Test
    void testThrowsWhenBrightnessNotInRange() {
        assertThrows(IllegalArgumentException.class, () -> {
            ramp.charFor(256);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            ramp.charFor(-1);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            inverted.charFor(256);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            inverted.charFor(-1);
        });
    }

    @Test
    void test255BrightnessGivesFirstSymbol() {
        assertEquals(' ', ramp.charFor(255));
    }

    @Test
    void test0BrightnessGivesLastSymbol() {
        assertEquals('@', ramp.charFor(0));
    }

    @Test
    void test120BrightnessGivesSixthSymbol() {
        assertEquals('+', ramp.charFor(120));
    }

    @Test
    void test0InvertedGivesFirstSymbol() {
        assertEquals(' ', inverted.charFor(0));
    }

    @Test
    void test255InvertedGivesLastSymbol() {
        assertEquals('@', inverted.charFor(255));
    }

    @Test
    void test120InvertedGivesFifthSymbol() {
        assertEquals('=', inverted.charFor(120));
    }
}