package vexora.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import vexora.ui.theme.Theme;

/** Shared drawing for the menu and the HUD. */
public final class Ui {
    private static final Style FONT = Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("vexora", "ui")));

    private Ui() {}

    /** Rounded rectangle; rows never overlap, so translucent colours stay even. */
    public static void round(DrawContext ctx, int x, int y, int w, int h, int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        for (int i = 0; i < r; i++) {
            int in = Geometry.inset(r, i);
            ctx.fill(x + in, y + i, x + w - in, y + i + 1, color);
            ctx.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
        ctx.fill(x, y + r, x + w, y + h - r, color);
    }

    public static void panel(DrawContext ctx, Theme t, int x, int y, int w, int h, int color) {
        round(ctx, x, y, w, h, t.radius(), color);
        int r = Math.min(t.radius(), Math.min(w, h) / 2);
        ctx.fill(x + r, y, x + w - r, y + 1, t.line());
        if (t.highlight() != 0) ctx.fill(x + r, y + 1, x + w - r, y + 2, t.highlight());
    }

    /** 16x8 switch; progress runs from 0 (off) to 1 (on). */
    public static void toggle(DrawContext ctx, Theme t, int x, int y, double progress) {
        round(ctx, x, y, 16, 8, 4, Theme.mix(0xFF34333F, t.accent() | 0xFF000000, progress));
        int knob = x + 1 + (int) Math.round(8 * progress);
        round(ctx, knob, y + 1, 6, 6, 3, Theme.mix(t.muted(), 0xFFFFFFFF, progress));
    }

    public static void slider(DrawContext ctx, Theme t, int x, int y, int w, double fraction) {
        int filled = (int) Math.round(w * Math.max(0, Math.min(1, fraction)));
        ctx.fill(x, y, x + w, y + 2, t.line() | 0xFF000000);
        ctx.fill(x, y, x + filled, y + 2, t.accent());
        round(ctx, x + Math.max(0, Math.min(w - 4, filled - 2)), y - 1, 4, 4, 2, 0xFFFFFFFF);
    }

    private static final Identifier CIRCLE = Identifier.of("vexora", "textures/ui/circle.png");

    /** Antialiased rounded rectangle: textured corners, so it stays smooth at any scale. */
    public static void smooth(DrawContext ctx, int x, int y, int w, int h, int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (w <= 0 || h <= 0) return;
        for (int i = 0; r > 0 && i < 4; i++) {
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, CIRCLE, i % 2 == 0 ? x : x + w - r, i < 2 ? y : y + h - r,
                    i % 2 * 32f, i / 2 * 32f, r, r, 32, 32, 64, 64, color);
        }
        ctx.fill(x + r, y, x + w - r, y + r, color);
        ctx.fill(x, y + r, x + w, y + h - r, color);
        ctx.fill(x + r, y + h - r, x + w - r, y + h, color);
    }

    public static void icon(DrawContext ctx, Icon icon, int x, int y, int size, int color) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, icon.texture, x, y, 0f, 0f, size, size, 32, 32, 32, 32, color);
    }

    public static int width(String s) {
        return MinecraftClient.getInstance().textRenderer.getWidth(Text.literal(s).setStyle(FONT));
    }

    public static String trim(String s, int max) {
        int end = s.length();
        while (end > 0 && width(s.substring(0, end)) > max) end = s.offsetByCodePoints(end, -1);
        return s.substring(0, end);
    }

    public static void text(DrawContext ctx, String s, int x, int y, int color) {
        ctx.drawText(MinecraftClient.getInstance().textRenderer, Text.literal(s).setStyle(FONT), x, y, color, false);
    }
}
