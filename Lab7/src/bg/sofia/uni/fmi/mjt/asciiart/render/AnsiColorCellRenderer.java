package bg.sofia.uni.fmi.mjt.asciiart.render;

public class AnsiColorCellRenderer implements CellRenderer {
    @Override
    public void appendCell(StringBuilder output, char symbol, int rgb) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }

        final int mask = 0xFF;
        final int move = 8;

        final int b = rgb & mask;
        rgb = rgb >> move;
        final int g = rgb & mask;
        rgb = rgb >> move;
        final int r = rgb & mask;

        output.append("\u001B[38;2;" + r + ";" + g + ";" + b + "m" + symbol);
    }

    @Override
    public void endRow(StringBuilder output) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }
        output.append("\u001B[0m");
    }
}
