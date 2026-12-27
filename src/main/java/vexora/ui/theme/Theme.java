package vexora.ui.theme;

/** ARGB colours and shape of the interface. */
public record Theme(int panel, int raised, int line, int accent, int text, int muted, int highlight, int radius) {
    public static int alpha(int argb, double alpha) {
        int a = (int) Math.round(Math.max(0, Math.min(1, alpha)) * 255);
        return a << 24 | argb & 0xFFFFFF;
    }

    public static int mix(int from, int to, double t) {
        double f = Math.max(0, Math.min(1, t));
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = from >>> shift & 255, b = to >>> shift & 255;
            out |= (int) Math.round(a + (b - a) * f) << shift;
        }
        return out;
    }
}
