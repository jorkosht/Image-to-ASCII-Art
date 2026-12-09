package bg.sofia.uni.fmi.mjt.asciiart.brightness;

public class LuminanceBrightness implements BrightnessConverter {
    private final double redWeight = 0.299;
    private final double greenWeight = 0.587;
    private final double blueWeight = 0.114;

    @Override
    public int brightness(int rgb) {
        final int mask = 0xFF;
        final int move = 8;
        int b = rgb & mask;
        rgb = rgb >> move;
        int g = rgb & mask;
        rgb = rgb >> move;
        int r = rgb & mask;

        return (int)Math.round(redWeight * r + greenWeight * g + blueWeight * b);
    }
}
