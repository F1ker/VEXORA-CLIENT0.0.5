package vexora.ui;

public final class Geometry {
    private Geometry() {}

    /** Horizontal inset of pixel row {@code row} (0 = outermost) of a rounded corner. */
    public static int inset(int radius, int row) {
        if (row >= radius) return 0;
        double dy = radius - row - 0.5;
        return (int) Math.round(radius - Math.sqrt(radius * radius - dy * dy));
    }
}
