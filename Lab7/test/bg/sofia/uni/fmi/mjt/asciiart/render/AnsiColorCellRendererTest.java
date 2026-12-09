package bg.sofia.uni.fmi.mjt.asciiart.render;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnsiColorCellRendererTest {
    AnsiColorCellRenderer renderer = new AnsiColorCellRenderer();

    @Test
    void testAppendCellThrowsWhenOutputIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            renderer.appendCell(null, '@', 25);
        });
    }

    @Test
    void testOrangeLastSymbol() {
        StringBuilder sb = new StringBuilder();
        renderer.appendCell(sb, '@', 0xFF8040);
        assertEquals("\u001B[38;2;255;128;64m@", sb.toString());
    }

    @Test
    void testRedThirdSymbol() {
        StringBuilder sb = new StringBuilder();
        renderer.appendCell(sb, ':', 0xFF0000);
        assertEquals("\u001B[38;2;255;0;0m:", sb.toString());
    }

    @Test
    void testGreenFourthSymbol() {
        StringBuilder sb = new StringBuilder();
        renderer.appendCell(sb, '-', 0x00FF00);
        assertEquals("\u001B[38;2;0;255;0m-", sb.toString());
    }

    @Test
    void testBlueFifthSymbol() {
        StringBuilder sb = new StringBuilder();
        renderer.appendCell(sb, '=', 0x0000FF);
        assertEquals("\u001B[38;2;0;0;255m=", sb.toString());
    }

    @Test
    void testWhiteSixthSymbol() {
        StringBuilder sb = new StringBuilder();
        renderer.appendCell(sb, '+', 0xFFFFFF);
        assertEquals("\u001B[38;2;255;255;255m+", sb.toString());
    }

    @Test
    void testBlackSeventhSymbol() {
        StringBuilder sb = new StringBuilder();
        renderer.appendCell(sb, '*', 0x000000);
        assertEquals("\u001B[38;2;0;0;0m*", sb.toString());
    }

    @Test
    void testEndRowWithValidStringBuilder() {
        StringBuilder sb = new StringBuilder();
        renderer.endRow(sb);
        assertEquals("\u001B[0m", sb.toString());
    }

    @Test
    void testEndRowThrowsWhenStringBuilderIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            renderer.endRow(null);
        });
    }
}
