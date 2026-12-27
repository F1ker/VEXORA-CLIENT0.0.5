package vexora.gui;

import java.util.*;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import vexora.VexoraClient;
import vexora.core.Category;
import vexora.core.Module;
import vexora.core.Setting;
import vexora.ui.Ui;
import vexora.ui.anim.Anim;
import vexora.ui.theme.Theme;
import vexora.ui.theme.ThemeManager;

/** VEXORA's redesigned, searchable ClickGUI. All controls edit live module settings. */
public final class ClickGui extends Screen {
    private interface Action { void run(double mouseX, double mouseY, int button); }
    private record Hit(int x, int y, int w, int h, Action action, boolean drag) {}

    private static final int SIDEBAR = 142;
    private static final int HEADER = 76;
    private final List<Hit> hits = new ArrayList<>();
    private final Set<Module> expanded = new HashSet<>();
    private final Map<Module, Anim> switches = new HashMap<>();
    private Category selected = Category.VISUAL;
    private String search = "";
    private boolean searchFocused;
    private boolean bindingFocused;
    private Setting.Key binding;
    private Setting.Text typing;
    private Hit dragging;
    private Setting.Slider activeSlider;
    private int activeSliderX, activeSliderW;
    private int scroll;
    private int maxScroll;
    private Theme look;
    private int clipLeft, clipTop, clipRight, clipBottom;

    public ClickGui() { super(Text.literal("VEXORA")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        hits.clear();
        look = VexoraClient.theme();
        ctx.fill(0, 0, width, height, 0xB9000000);

        int frameW = Math.max(320, Math.min(1040, width - 24));
        int frameH = Math.max(240, Math.min(680, height - 24));
        int fx = (width - frameW) / 2;
        int fy = (height - frameH) / 2;
        panel(ctx, fx, fy, frameW, frameH, look.panel());
        panel(ctx, fx, fy, SIDEBAR, frameH, look.raised());
        ctx.fill(fx + SIDEBAR, fy + HEADER, fx + frameW, fy + HEADER + 1, look.line());

        drawBrand(ctx, fx, fy);
        drawSidebar(ctx, fx, fy, frameH);
        drawHeader(ctx, fx, fy, frameW);
        int contentX = fx + SIDEBAR + 18;
        int contentY = fy + HEADER + 18;
        int contentW = frameW - SIDEBAR - 36;
        int contentH = frameH - HEADER - 34;
        clipLeft = contentX; clipTop = contentY; clipRight = contentX + contentW; clipBottom = contentY + contentH;
        ctx.enableScissor(clipLeft, clipTop, clipRight, clipBottom);
        drawModules(ctx, contentX, contentY, contentW, contentH, mouseX, mouseY);
        ctx.disableScissor();

        if (bindingFocused) drawHint(ctx, fx, fy + frameH - 34, frameW, "Press a key  •  ESC to clear");
        else if (typing != null) drawHint(ctx, fx, fy + frameH - 34, frameW, "Type a value  •  ENTER to finish");
    }

    private void drawBrand(DrawContext ctx, int x, int y) {
        Ui.icon(ctx, vexora.ui.Icon.LOGO, x + 16, y + 13, 34, look.accent());
        Ui.text(ctx, "VEXORA", x + 58, y + 17, look.text());
        Ui.text(ctx, "CLIENT  /  0.0.3  •  PREVIEW", x + 58, y + 32, look.muted());
    }

    private void drawSidebar(DrawContext ctx, int x, int y, int h) {
        Ui.text(ctx, "CATEGORIES", x + 18, y + 76, look.muted());
        int rowY = y + 98;
        for (Category category : Category.values()) {
            boolean active = selected == category;
            int cy = rowY;
            if (active) Ui.round(ctx, x + 10, cy, SIDEBAR - 20, 34, 8, Theme.alpha(look.accent(), 0.20));
            String name = category.name().substring(0, 1) + category.name().substring(1).toLowerCase(Locale.ROOT);
            Ui.text(ctx, active ? "◆" : "◇", x + 22, cy + 11, active ? look.accent() : look.muted());
            Ui.text(ctx, name, x + 42, cy + 11, active ? look.text() : look.muted());
            hit(x + 10, cy, SIDEBAR - 20, 34, (mx, my, b) -> { selected = category; scroll = 0; }, false);
            rowY += 42;
        }
        Ui.text(ctx, "RIGHT SHIFT", x + 18, y + h - 40, look.muted());
        Ui.text(ctx, "to close menu", x + 18, y + h - 25, look.muted());
    }

    private void drawHeader(DrawContext ctx, int x, int y, int w) {
        Ui.text(ctx, selected.name().toUpperCase(Locale.ROOT), x + SIDEBAR + 20, y + 18, look.text());
        Ui.text(ctx, "Manage modules and customize your client", x + SIDEBAR + 20, y + 34, look.muted());

        int controlsX = x + w - 300;
        int searchW = 122;
        Ui.round(ctx, controlsX, y + 13, searchW, 30, 8,
                searchFocused ? Theme.alpha(look.accent(), 0.22) : look.raised());
        Ui.text(ctx, search.isEmpty() ? "Search..." : Ui.trim(search, 90), controlsX + 9, y + 23,
                search.isEmpty() ? look.muted() : look.text());
        hit(controlsX, y + 13, searchW, 30, (mx, my, b) -> { searchFocused = true; typing = null; binding = null; }, false);

        String[] names = {"Liquid Glass", "Classic", "Orange", "Violet", "Red Dark", "Custom"};
        int[] colors = {0xFF7DD3FC, 0xFFE5E7EB, 0xFFFF7A1A, 0xFFA855F7, 0xFFEF4444, VexoraClient.accent.argb};
        int tx = controlsX + searchW + 10;
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            int bx = tx + i * 27;
            boolean active = (i == 0 && ThemeManager.GLASS.equals(VexoraClient.surface.value))
                    || (i == 1 && ThemeManager.CLASSIC.equals(VexoraClient.surface.value))
                    || (i >= 2 && VexoraClient.theme.value.equals(names[i].equals("Orange") ? ThemeManager.ORANGE : names[i].equals("Violet") ? ThemeManager.VIOLET : names[i].equals("Red Dark") ? ThemeManager.RED : ThemeManager.CUSTOM));
            Ui.round(ctx, bx - 1, y + 16, 24, 24, 7, active ? look.accent() : look.line());
            Ui.round(ctx, bx + 2, y + 19, 18, 18, 5, colors[i]);
            hit(bx - 2, y + 12, 26, 32, (mx, my, b) -> {
                if (idx == 0) VexoraClient.surface.value = ThemeManager.GLASS;
                else if (idx == 1) VexoraClient.surface.value = ThemeManager.CLASSIC;
                else VexoraClient.theme.value = idx == 2 ? ThemeManager.ORANGE : idx == 3 ? ThemeManager.VIOLET : idx == 4 ? ThemeManager.RED : ThemeManager.CUSTOM;
            }, false);
        }

    }

    private void pill(DrawContext ctx, int x, int y, int w, String text, boolean active) {
        Ui.round(ctx, x, y, w, 32, 8, active ? Theme.alpha(look.accent(), 0.23) : look.raised());
        Ui.text(ctx, text, x + 10, y + 11, active ? look.accent() : look.muted());
    }

    private void drawModules(DrawContext ctx, int x, int y, int w, int h, int mouseX, int mouseY) {
        int contentY = y - scroll;
        int cardGap = 10;
        int cardW = Math.max(220, w);
        int total = 0;
        List<Module> modules = VexoraClient.MODULES.modules.stream()
                .filter(m -> m.category == selected)
                .filter(m -> search.isBlank() || m.name.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))
                .toList();

        for (Module module : modules) {
            int cardY = contentY;
            int headerH = 54;
            int settingsH = expanded.contains(module) ? estimateSettingsHeight(module, cardW) : 0;
            int cardH = headerH + settingsH;
            panel(ctx, x, cardY, cardW, cardH, look.raised());
            Ui.text(ctx, module.name, x + 16, cardY + 13, look.text());
            Ui.text(ctx, module.category.name().toLowerCase(Locale.ROOT) + " module",
                    x + 16, cardY + 30, look.muted());
            long now = System.currentTimeMillis();
            double target = module.isEnabled() ? 1 : 0;
            double progress = switches.computeIfAbsent(module, m -> new Anim(170, target)).toward(target, now);
            Ui.toggle(ctx, look, x + cardW - 42, cardY + 20, progress);
            hit(x, cardY, cardW - 58, headerH, (mx, my, b) -> {
                if (b == 0 && module.toggleable) module.setEnabled(!module.isEnabled());
                else if (b == 1) { if (!expanded.remove(module)) expanded.add(module); }
            }, false);
            hit(x + cardW - 54, cardY, 48, headerH, (mx, my, b) -> {
                if (!expanded.remove(module)) expanded.add(module);
            }, false);

            if (expanded.contains(module)) drawSettings(ctx, module, x + 12, cardY + headerH, cardW - 24);
            contentY += cardH + cardGap;
            total += cardH + cardGap;
        }
        if (modules.isEmpty()) {
            Ui.text(ctx, search.isBlank() ? "No modules in this category yet" : "No matching modules",
                    x + 8, y + 14, look.muted());
        }
        maxScroll = Math.max(0, total - h);
        scroll = Math.min(scroll, maxScroll);
    }

    private int estimateSettingsHeight(Module module, int width) {
        int result = 12;
        for (Setting s : module.settings) if (s.visible.getAsBoolean()) {
            if (s instanceof Setting.Color) result += 58;
            else if (s instanceof Setting.Multi m) result += 32 + m.options.size() * 25;
            else result += 42;
        }
        return result + 8;
    }

    private void drawSettings(DrawContext ctx, Module module, int x, int y, int w) {
        ctx.fill(x, y, x + w, y + 1, look.line());
        y += 8;
        for (Setting setting : module.settings) {
            if (!setting.visible.getAsBoolean()) continue;
            y = drawSetting(ctx, setting, x, y, w);
        }
        int resetY = y + 2;
        Ui.round(ctx, x, resetY, Math.min(150, w), 27, 7, Theme.alpha(look.accent(), 0.17));
        Ui.text(ctx, "Reset settings", x + 10, resetY + 9, look.accent());
        hit(x, resetY, Math.min(150, w), 27, (mx, my, b) -> module.resetSettings(), false);
    }

    private int drawSetting(DrawContext ctx, Setting s, int x, int y, int w) {
        String name = s.name;
        if (s instanceof Setting.Toggle t) {
            Ui.text(ctx, name, x + 4, y + 8, look.text());
            Ui.toggle(ctx, look, x + w - 28, y + 7, t.value ? 1 : 0);
            hit(x, y, w, 29, (mx, my, b) -> t.value = !t.value, false);
            return y + 32;
        }
        if (s instanceof Setting.Slider sl) {
            Ui.text(ctx, name, x + 4, y + 3, look.text());
            String value = String.format(Locale.ROOT, "%.2f", sl.value);
            Ui.text(ctx, value, x + w - 48, y + 3, look.accent());
            int sx = x + 4, sy = y + 23, sw = Math.max(48, w - 12);
            double ratio = (sl.value - sl.min) / Math.max(0.000001, sl.max - sl.min);
            ratio = Math.max(0, Math.min(1, ratio));
            // Custom rounded slider: recessed rail, accent fill and a high-contrast thumb.
            Ui.round(ctx, sx, sy + 2, sw, 6, 3, look.panel());
            Ui.round(ctx, sx, sy + 2, Math.max(4, (int)(sw * ratio)), 6, 3, look.accent());
            int knobX = sx + (int)(sw * ratio) - 6;
            Ui.round(ctx, knobX, sy - 2, 12, 14, 6, 0xFF080B13);
            Ui.round(ctx, knobX + 1, sy - 1, 10, 12, 5, 0xFFF1F3F8);
            Ui.round(ctx, knobX + 3, sy + 1, 6, 8, 3, look.accent());
            hit(sx - 2, sy - 8, sw + 4, 24, (mx, my, b) -> {
                activeSlider = sl; activeSliderX = sx; activeSliderW = sw;
                sl.set(sl.min + Math.max(0, Math.min(1, (mx - sx) / sw)) * (sl.max - sl.min));
            }, true);
            return y + 42;
        }
        if (s instanceof Setting.Mode m) {
            Ui.text(ctx, name, x + 4, y + 8, look.text());
            Ui.round(ctx, x + w - 142, y + 2, 138, 27, 7, look.panel());
            String value = Ui.trim(m.value, 102);
            Ui.text(ctx, value + "  ▾", x + w - 132, y + 10, look.accent());
            hit(x, y, w, 31, (mx, my, b) -> { if (b == 1) m.value = m.options.get(0); else m.next(); }, false);
            return y + 35;
        }
        if (s instanceof Setting.Key k) {
            String value = binding == k ? "PRESS KEY..." : keyName(k.code);
            Ui.text(ctx, name, x + 4, y + 8, look.text());
            Ui.round(ctx, x + w - 142, y + 2, 138, 27, 7, binding == k ? Theme.alpha(look.accent(), .22) : look.panel());
            Ui.text(ctx, value, x + w - 132, y + 10, binding == k ? look.accent() : look.muted());
            hit(x, y, w, 31, (mx, my, b) -> { binding = k; bindingFocused = true; searchFocused = false; typing = null; }, false);
            return y + 35;
        }
        if (s instanceof Setting.Text t) {
            Ui.text(ctx, name, x + 4, y + 8, look.text());
            Ui.round(ctx, x + w - 190, y + 2, 186, 27, 7, typing == t ? Theme.alpha(look.accent(), .20) : look.panel());
            Ui.text(ctx, Ui.trim(t.value + (typing == t ? "_" : ""), 164), x + w - 180, y + 10, look.muted());
            hit(x, y, w, 31, (mx, my, b) -> { typing = t; binding = null; bindingFocused = false; searchFocused = false; }, false);
            return y + 35;
        }
        if (s instanceof Setting.Color c) {
            Ui.text(ctx, name, x + 4, y + 8, look.text());
            int[] swatches = {0xFFFF8A24, 0xFF6C4CF1, 0xFF24B8A6, 0xFFE64B65, 0xFFFFFFFF, 0xFF24242C};
            for (int i = 0; i < swatches.length; i++) {
                int sx = x + w - 6 - (swatches.length - i) * 25;
                Ui.round(ctx, sx, y + 4, 20, 20, 6, swatches[i]);
                if ((c.argb | 0xFF000000) == swatches[i]) Ui.round(ctx, sx - 2, y + 2, 24, 24, 7, look.accent());
                final int color = swatches[i];
                hit(sx - 2, y + 2, 24, 24, (mx, my, b) -> c.argb = color, false);
            }
            int hueX = x + 4, hueY = y + 34, hueW = Math.max(40, w - 8);
            for (int i = 0; i < 48; i++) {
                int segmentX = hueX + i * hueW / 48;
                int nextX = hueX + (i + 1) * hueW / 48;
                ctx.fill(segmentX, hueY, Math.max(segmentX + 1, nextX), hueY + 7,
                        0xFF000000 | java.awt.Color.HSBtoRGB(i / 48.0f, 0.82f, 1.0f) & 0xFFFFFF);
            }
            hit(hueX, hueY - 3, hueW, 13, (mx, my, b) -> {
                float hue = (float) Math.max(0, Math.min(1, (mx - hueX) / (double) hueW));
                c.argb = 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.82f, 1.0f) & 0xFFFFFF;
            }, true);
            return y + 56;
        }
        if (s instanceof Setting.Multi m) {
            Ui.text(ctx, name, x + 4, y + 4, look.text());
            y += 25;
            for (String option : m.options) {
                boolean active = m.selected.contains(option);
                Ui.round(ctx, x + 4, y, w - 8, 22, 5, active ? Theme.alpha(look.accent(), .15) : look.panel());
                Ui.text(ctx, (active ? "✓  " : "○  ") + option, x + 12, y + 7, active ? look.accent() : look.muted());
                hit(x + 4, y, w - 8, 22, (mx, my, b) -> m.flip(option), false);
                y += 25;
            }
            return y + 3;
        }
        return y;
    }


    private String keyName(int code) {
        return code < 0 ? "NOT SET" : InputUtil.Type.KEYSYM.createFromCode(code).getLocalizedText().getString();
    }

    private void panel(DrawContext ctx, int x, int y, int w, int h, int color) {
        Ui.panel(ctx, look, x, y, w, h, color);
        if (ThemeManager.GLASS.equals(VexoraClient.surface.value)) {
            ctx.fill(x + look.radius(), y + 1, x + w - look.radius(), y + 2, 0x20FFFFFF);
        }
    }

    private void drawHint(DrawContext ctx, int x, int y, int w, String text) {
        Ui.text(ctx, text, x + SIDEBAR + 20, y, look.accent());
    }

    private void hit(int x, int y, int w, int h, Action action, boolean drag) {
        // Content hitboxes are clipped to the scroll viewport; sidebar/header remain unrestricted.
        boolean intersects = x < clipRight && x + w > clipLeft && y < clipBottom && y + h > clipTop;
        boolean contentRegion = x >= clipLeft - 1 && x < clipRight + 1;
        if (contentRegion) {
            if (!intersects) return;
            int nx = Math.max(x, clipLeft), ny = Math.max(y, clipTop);
            int nr = Math.min(x + w, clipRight), nb = Math.min(y + h, clipBottom);
            hits.add(new Hit(nx, ny, nr - nx, nb - ny, action, drag));
        } else hits.add(new Hit(x, y, w, h, action, drag));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() >= 2 && binding == null && VexoraClient.openKey.matchesMouse(click)) { close(); return true; }
        if (searchFocused) { searchFocused = false; }
        if (bindingFocused) { bindingFocused = false; binding = null; }
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (click.x() >= h.x && click.x() < h.x + h.w && click.y() >= h.y && click.y() < h.y + h.h) {
                if (h.drag) dragging = h;
                h.action.run(click.x(), click.y(), click.button());
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (activeSlider != null) {
            activeSlider.set(activeSlider.min + Math.max(0, Math.min(1, (click.x() - activeSliderX) / activeSliderW)) * (activeSlider.max - activeSlider.min));
            return true;
        }
        if (dragging == null) return false;
        dragging.action.run(click.x(), click.y(), click.button());
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) { dragging = null; activeSlider = null; return true; }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (mx < clipLeft || mx > clipRight || my < clipTop || my > clipBottom) return false;
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (vertical * 28)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (bindingFocused && binding != null) {
            binding.code = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE ? -1 : key;
            binding = null; bindingFocused = false; return true;
        }
        if (searchFocused) {
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER) searchFocused = false;
            else if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) search = search.substring(0, search.length() - 1);
            return true;
        }
        if (typing != null) {
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER) typing = null;
            else if (key == GLFW.GLFW_KEY_BACKSPACE && !typing.value.isEmpty()) typing.value = typing.value.substring(0, typing.value.length() - 1);
            return true;
        }
        if (VexoraClient.openKey.matchesKey(input) || key == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        String chars = new String(Character.toChars(input.codepoint()));
        if (searchFocused && search.length() < 48) { search += chars; return true; }
        if (typing != null && typing.value.length() < 64) { typing.value += chars; return true; }
        return false;
    }

    @Override
    public void removed() { VexoraClient.save(); }
    @Override
    public boolean shouldPause() { return false; }
}
