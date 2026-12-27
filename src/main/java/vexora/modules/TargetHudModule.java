package vexora.modules;

import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import vexora.VexoraClient;
import vexora.core.Category;
import vexora.core.Module;
import vexora.core.Setting;
import vexora.ui.Ui;
import vexora.ui.theme.Theme;

/**
 * Target HUD for the living entity under the crosshair. Old: rounded-square head and health bar.
 * New: round head, equipment slots and a circular health ring. Each has its own position and size.
 */
public final class TargetHudModule extends Module {
    private static final Identifier RIM = texture("rim");
    private static final Identifier SQUARE_RIM = texture("square_rim");
    private static final Identifier RING = texture("health_ring");
    private static final Identifier CIRCLE = texture("circle");
    private static final int HEIGHT = 44;

    private final Setting.Mode design = add(new Setting.Mode("Design", "Old", "New"));
    private final Setting.Toggle players = add(new Setting.Toggle("Show Players", true));
    private final Setting.Toggle mobs = add(new Setting.Toggle("Show Mobs", true));
    // "X", "Y", "Size" keep their names so that saved configs still load for the Old design.
    private final Setting.Slider oldX = add(new Setting.Slider("X", 600, 0, 2500));
    private final Setting.Slider oldY = add(new Setting.Slider("Y", 70, 0, 1500));
    private final Setting.Slider oldSize = add(new Setting.Slider("Size", 1.0, 0.6, 1.8));
    private final Setting.Slider newX = add(new Setting.Slider("New X", 600, 0, 2500));
    private final Setting.Slider newY = add(new Setting.Slider("New Y", 130, 0, 1500));
    private final Setting.Slider newSize = add(new Setting.Slider("New Size", 1.0, 0.6, 1.8));
    private final Setting.Toggle distance = add(new Setting.Toggle("Show Distance", true));

    private LivingEntity lastTarget;
    private long lastSeen, lastFrame;
    private float visibility, shownHealth = 1f;
    /** Screen rectangle of the last drawn panel, used by the drag editor. */
    private int boxX, boxY, boxW, boxH;
    private double dragX, dragY;
    private boolean dragging;

    public TargetHudModule() {
        super("Target HUD", Category.HUD, true);
        for (Setting s : new Setting[]{oldX, oldY, oldSize}) s.visible = () -> !isNew();
        for (Setting s : new Setting[]{newX, newY, newSize}) s.visible = this::isNew;
    }

    private static Identifier texture(String name) {
        return Identifier.of("vexora", "textures/ui/" + name + ".png");
    }

    private boolean isNew() { return "New".equals(design.value); }

    @Override
    public void onHudRender(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        long now = System.currentTimeMillis();
        float dt = lastFrame == 0 ? 0 : Math.min(0.1f, (now - lastFrame) / 1000f);
        lastFrame = now;

        LivingEntity target = null;
        if (mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity living
                && living != mc.player && isAllowed(living)) {
            target = living;
        }
        if (target != null) {
            if (target != lastTarget) shownHealth = fraction(target);
            lastTarget = target;
            lastSeen = now;
        }

        if (mc.currentScreen instanceof ChatScreen) { // editor: always show something to drag
            LivingEntity preview = target != null ? target : mc.player;
            draw(ctx, mc, preview, fraction(preview), 1f);
            return;
        }

        // Stays for a moment after the crosshair leaves, then fades. Same speed at any frame rate.
        boolean wanted = lastTarget != null && now - lastSeen < 1200L;
        visibility += ((wanted ? 1f : 0f) - visibility) * (1f - (float) Math.exp(-dt * 14));
        if (lastTarget == null || visibility < 0.02f) {
            if (!wanted) lastTarget = null;
            return;
        }
        shownHealth += (fraction(lastTarget) - shownHealth) * (1f - (float) Math.exp(-dt * 10));
        draw(ctx, mc, lastTarget, shownHealth, visibility);
    }

    private boolean isAllowed(LivingEntity entity) {
        return entity instanceof PlayerEntity ? players.value : mobs.value;
    }

    private static float fraction(LivingEntity e) {
        return Math.max(0, Math.min(1, e.getHealth() / Math.max(1f, e.getMaxHealth())));
    }

    private void draw(DrawContext ctx, MinecraftClient mc, LivingEntity target, float health, float alpha) {
        String name = Ui.trim(target.getName().getString(), 180);
        String away = distance.value && target != mc.player
                ? String.format(Locale.ROOT, "%.1fm", mc.player.distanceTo(target)) : "";
        int nameRow = Ui.width(name) + (away.isEmpty() ? 0 : Ui.width(away) + 8);
        // Content decides the width, so a full nickname always fits.
        int w = isNew() ? 44 + Math.max(nameRow, 90) + 47 : 44 + Math.max(nameRow, 86) + 8;

        float size = (float) (isNew() ? newSize.value : oldSize.value);
        boxW = Math.round(w * size);
        boxH = Math.round(HEIGHT * size);
        boxX = clamp((int) (isNew() ? newX.value : oldX.value), mc.getWindow().getScaledWidth() - boxW);
        boxY = clamp((int) (isNew() ? newY.value : oldY.value), mc.getWindow().getScaledHeight() - boxH);

        Theme t = VexoraClient.theme();
        float pop = size * (0.92f + 0.08f * alpha);
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate(boxX + boxW / 2f, boxY + boxH / 2f);
        m.scale(pop, pop);
        m.translate(-w / 2f, -HEIGHT / 2f);

        Ui.smooth(ctx, 0, 0, w, HEIGHT, 10, fade(t.panel(), alpha));
        if (t.highlight() != 0) ctx.fill(10, 0, w - 10, 1, fade(t.highlight(), alpha));
        avatar(ctx, t, target, 6, 6, 32, isNew(), alpha);

        Ui.text(ctx, name, 44, 7, fade(t.text(), alpha));
        if (!away.isEmpty()) {
            int awayX = isNew() ? w - 47 - Ui.width(away) : w - 8 - Ui.width(away);
            Ui.text(ctx, away, awayX, 7, fade(t.muted(), alpha));
        }
        if (isNew()) {
            equipment(ctx, t, target, 44, 22, alpha);
            ring(ctx, t, target, w - 39, 6, health, alpha);
        } else {
            Ui.text(ctx, String.format(Locale.ROOT, "%.1f HP", Math.max(0, target.getHealth())),
                    44, 19, fade(t.muted(), alpha));
            int barW = w - 52;
            Ui.smooth(ctx, 44, 31, barW, 7, 3, fade(0xFF2A2B33, alpha));
            int filled = Math.round(barW * health);
            if (filled > 0) Ui.smooth(ctx, 44, 31, Math.max(7, filled), 7, 3, fade(t.accent(), alpha));
        }
        m.popMatrix();
    }

    private static int clamp(int value, int max) { return Math.max(0, Math.min(value, Math.max(0, max))); }

    /** Multiplies the colour's own transparency by the fade. */
    private static int fade(int argb, float alpha) { return Theme.alpha(argb, (argb >>> 24) / 255.0 * alpha); }

    /**
     * Skin face (with hat layer) cut to a circle or rounded square in 96 thin rows,
     * then edged with an antialiased rim that hides the steps.
     */
    private void avatar(DrawContext ctx, Theme t, LivingEntity entity, int x, int y, int size,
                        boolean round, float alpha) {
        final int rows = 96;
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate(x, y);
        m.scale(size / (float) rows, size / (float) rows);
        Identifier skin = entity instanceof AbstractClientPlayerEntity player
                ? player.getSkin().body().texturePath() : null;
        for (int row = 0; row < rows; row++) {
            int inset = inset(row, rows, round ? rows / 2 : 22);
            int width = rows - inset * 2;
            if (width <= 0) continue;
            if (skin == null) { // mobs have no player skin
                ctx.fill(inset, row, inset + width, row + 1, fade(Theme.mix(0xFF242A39, t.accent(), 0.25), alpha));
                continue;
            }
            // The face is the 8x8 area at (8,8), the hat at (40,8); 12 virtual pixels per skin pixel.
            for (int u : new int[]{8, 40}) {
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, skin, inset, row, u * 12 + inset, 8 * 12 + row,
                        width, 1, width, 1, 64 * 12, 64 * 12, fade(0xFFFFFFFF, alpha));
            }
        }
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, round ? RIM : SQUARE_RIM, 0, 0, 0f, 0f, rows, rows,
                96, 96, 96, 96, fade(Theme.mix(0xFF30323D, t.accent(), 0.35), alpha));
        m.popMatrix();
        if (skin == null) {
            String text = entity.getName().getString().strip();
            String mark = text.isEmpty() ? "?" : text.substring(0, text.offsetByCodePoints(0, 1));
            Ui.text(ctx, mark, x + (size - Ui.width(mark)) / 2, y + size / 2 - 4, fade(t.text(), alpha));
        }
    }

    private static int inset(int row, int size, int radius) {
        double edge = Math.min(row + 0.5, size - row - 0.5);
        if (edge >= radius) return 0;
        double dy = radius - edge;
        return (int) Math.round(radius - Math.sqrt(radius * radius - dy * dy));
    }

    /** Main hand, off hand, then armour from head to feet; empty slots show a cross. */
    private void equipment(DrawContext ctx, Theme t, LivingEntity e, int x, int y, float alpha) {
        ItemStack[] stacks = {
                e.getMainHandStack(), e.getOffHandStack(),
                e.getEquippedStack(EquipmentSlot.HEAD), e.getEquippedStack(EquipmentSlot.CHEST),
                e.getEquippedStack(EquipmentSlot.LEGS), e.getEquippedStack(EquipmentSlot.FEET)
        };
        var m = ctx.getMatrices();
        for (int i = 0; i < stacks.length; i++) {
            int sx = x + i * 15 + (i >= 2 ? 2 : 0); // small gap between hands and armour
            Ui.smooth(ctx, sx, y, 14, 14, 4, fade(0x22FFFFFF, alpha));
            if (stacks[i].isEmpty()) {
                Ui.text(ctx, "×", sx + (14 - Ui.width("×")) / 2, y + 3, fade(t.muted(), alpha));
            } else if (alpha > 0.6f) { // item models cannot be drawn translucent
                m.pushMatrix();
                m.translate(sx + 1, y + 1);
                m.scale(0.75f, 0.75f);
                ctx.drawItem(stacks[i], 0, 0);
                m.popMatrix();
            }
        }
    }

    private void ring(DrawContext ctx, Theme t, LivingEntity e, int x, int y, float health, float alpha) {
        ringFrame(ctx, x, y, 100, fade(0xFF30323D, alpha));
        int frame = health <= 0 ? 0 : Math.max(1, Math.round(health * 100));
        ringFrame(ctx, x, y, frame, fade(t.accent(), alpha));
        float hp = Math.max(0, e.getHealth());
        String value = String.format(Locale.ROOT, hp >= 100 ? "%.0f" : "%.1f", hp);
        Ui.text(ctx, value, x + 16 - Ui.width(value) / 2, y + 12, fade(t.text(), alpha));
    }

    private void ringFrame(DrawContext ctx, int x, int y, int frame, int color) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, RING, x, y, frame % 10 * 96f, frame / 10 * 96f,
                32, 32, 96, 96, 960, 1056, color);
    }

    private boolean inside(double mx, double my) {
        return mx >= boxX && mx < boxX + boxW && my >= boxY && my < boxY + boxH;
    }

    public boolean editorScroll(double mx, double my, double amount) {
        if (!isEnabled() || !(MinecraftClient.getInstance().currentScreen instanceof ChatScreen)) return false;
        if (amount == 0 || !inside(mx, my)) return false;
        Setting.Slider size = isNew() ? newSize : oldSize;
        size.set(size.value + (amount > 0 ? 0.05 : -0.05));
        return true;
    }

    public boolean editorClick(double mx, double my) {
        if (!isEnabled() || !inside(mx, my)) return false;
        dragging = true;
        dragX = mx - boxX;
        dragY = my - boxY;
        return true;
    }

    public boolean isEditorDragging() { return dragging; }

    public void editorDrag(double mx, double my) {
        if (!dragging) return;
        (isNew() ? newX : oldX).set(mx - dragX);
        (isNew() ? newY : oldY).set(my - dragY);
    }

    public void editorRelease() { dragging = false; }
}
