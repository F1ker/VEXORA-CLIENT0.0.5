package vexora.ui.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import vexora.VexoraClient;
import vexora.ui.Ui;
import vexora.ui.theme.Theme;

/** Branded VEXORA startup transition. The percentage represents this client-side presentation sequence. */
public final class VexoraSplashScreen extends Screen {
    private final long startedAt = System.nanoTime();
    private static final long DURATION_NS = 2_800_000_000L;

    public VexoraSplashScreen() { super(Text.literal("VEXORA Loading")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Theme theme = VexoraClient.theme();
        double elapsed = Math.max(0, (System.nanoTime() - startedAt) / (double) DURATION_NS);
        double progress = Math.min(1, elapsed);
        int pct = (int)Math.round(progress * 100);
        ctx.fill(0, 0, width, height, 0xFF070A12);
        for (int i = 0; i < 24; i++) {
            int inset = i * 17;
            int alpha = Math.max(2, 17 - i / 2);
            ctx.fill(inset, height / 2 - 1, width - inset, height / 2 + 1,
                    (alpha << 24) | (theme.accent() & 0xFFFFFF));
        }
        int center = width / 2;
        int logoY = height / 2 - 68;
        String logo = "VEXORA";
        ctx.drawText(textRenderer, logo, center - textRenderer.getWidth(logo) / 2, logoY,
                0xFFFFFFFF, false);
        String client = "CLIENT  /  0.0.3";
        ctx.drawText(textRenderer, client, center - textRenderer.getWidth(client) / 2,
                logoY + 20, theme.accent(), false);

        int barW = Math.min(300, Math.max(180, width - 80));
        int barX = center - barW / 2;
        int barY = height / 2 + 18;
        Ui.round(ctx, barX, barY, barW, 7, 4, 0xFF242A38);
        Ui.round(ctx, barX, barY, Math.max(2, (int)(barW * progress)), 7, 4, theme.accent());
        String percent = pct + "%";
        ctx.drawText(textRenderer, percent, center - textRenderer.getWidth(percent) / 2,
                barY + 17, 0xFFE8ECF5, false);
        String stage = pct < 28 ? "INITIALIZING VEXORA" : pct < 62 ? "LOADING INTERFACE" : pct < 90 ? "PREPARING THEMES" : "READY";
        ctx.drawText(textRenderer, stage, center - textRenderer.getWidth(stage) / 2,
                barY + 34, 0xFF858DA0, false);
        String footer = "FABRIC  •  MINECRAFT 1.21.11";
        ctx.drawText(textRenderer, footer, center - textRenderer.getWidth(footer) / 2,
                height - 24, 0xFF626B7E, false);
        if (progress >= 1) {
            MinecraftClient.getInstance().setScreen(new VexoraTitleScreen());
        }
    }

    @Override public boolean shouldPause() { return false; }
}
