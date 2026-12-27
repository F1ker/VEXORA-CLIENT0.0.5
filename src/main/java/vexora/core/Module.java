package vexora.core;

import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class Module {
    /** Also the config key and translation key: do not rename. */
    public final String name;
    public final Category category;
    public final boolean toggleable;
    public final List<Setting> settings = new ArrayList<>();
    public final Setting.Key key = new Setting.Key("Keybind");
    private boolean enabled;
    boolean keyWasDown;

    public Module(String name, Category category, boolean toggleable) {
        this.name = name;
        this.category = category;
        this.toggleable = toggleable;
        if (toggleable) settings.add(key);
    }

    public <T extends Setting> T add(T s) {
        if (settings.stream().anyMatch(o -> o.name.equals(s.name))) {
            throw new IllegalArgumentException("duplicate setting " + name + " / " + s.name);
        }
        settings.add(s);
        return s;
    }

    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean v) {
        if (!toggleable || enabled == v) return;
        enabled = v;
        try {
            if (v) onEnable(MinecraftClient.getInstance());
            else onDisable(MinecraftClient.getInstance());
        } catch (RuntimeException | LinkageError e) {
            fail(e);
        }
    }

    /** A broken module is switched off instead of crashing the game. */
    void fail(Throwable cause) {
        System.err.println("[VEXORA] module " + name + " failed");
        cause.printStackTrace();
        if (!toggleable) return;
        enabled = false;
        try {
            onDisable(MinecraftClient.getInstance());
        } catch (RuntimeException | LinkageError e) {
            e.printStackTrace();
        }
    }

    public void resetSettings() { settings.forEach(Setting::reset); }

    public void onTick(MinecraftClient mc) {}
    public void onHudRender(DrawContext context) {}
    protected void onEnable(MinecraftClient mc) {}
    protected void onDisable(MinecraftClient mc) {}
}
