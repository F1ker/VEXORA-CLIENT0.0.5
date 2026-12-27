package vexora.ui.theme;

public final class ThemeManager {
    public static final String ORANGE = "VEXORA Orange", VIOLET = "VEXORA Violet", RED = "VEXORA Red Dark", DARK = "Dark", CUSTOM = "Custom";
    public static final String CLASSIC = "Classic", GLASS = "Liquid Glass";

    private ThemeManager() {}

    public static Theme resolve(String accentName, int custom, String surface, double opacity) {
        int accent = switch (accentName) {
            case ORANGE -> 0xFFFF8426;
            case VIOLET -> 0xFF6C4CF1;
            case RED -> 0xFFE0242F;
            case DARK -> 0xFF8A8A95;
            case CUSTOM -> custom;
            default -> 0xFFFF8426;
        };
        // Liquid Glass uses layered translucent surfaces and a soft highlight.
        // True scene blur is intentionally not claimed; it requires a dedicated framebuffer pass.
        boolean glass = GLASS.equals(surface);
        double a = glass ? opacity * 0.28 : opacity;
        return new Theme(
                Theme.alpha(glass ? 0x282B35 : 0x141519, a),
                Theme.alpha(glass ? 0x343B49 : 0x1E2026, a),
                glass ? 0x55FFFFFF : Theme.alpha(0x30323A, a),
                accent, 0xFFF2F1F7, 0xFF8D8BA0,
                glass ? 0x24FFFFFF : 0,
                glass ? 10 : 7);
    }
}
