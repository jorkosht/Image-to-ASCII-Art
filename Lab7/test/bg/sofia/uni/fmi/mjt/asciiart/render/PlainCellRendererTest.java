package bg.sofia.uni.fmi.mjt.asciiart.render;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlainCellRendererTest {
    PlainCellRenderer renderer = new PlainCellRenderer();

    @Test
    void testThrowsWhenOutputIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            renderer.appendCell(null, '%', 0);
        });
    }

    @Test
    void testFirstSymbol() {
        StringBuilder sb = new StringBuilder();
        renderer.appendCell(sb, ' ', 0);
        assertEquals(" ", sb.toString());
    }

    @Test
    void testLastSymbol() {
        StringBuilder sb = new StringBuilder();
        renderer.appendCell(sb, '@', 0);
        assertEquals("@", sb.toString());
    }

    @Test
    void testEighthSymbol() {
        StringBuilder sb = new StringBuilder();
        renderer.appendCell(sb, '#', 0);
        assertEquals("#", sb.toString());
    }
}