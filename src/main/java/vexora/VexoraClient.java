package vexora;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import vexora.core.*;
import vexora.core.Module;
import vexora.gui.ClickGui;
import vexora.ui.theme.Theme;
import vexora.ui.theme.ThemeManager;
import vexora.modules.FullBrightModule;
import vexora.modules.HudModule;
import vexora.modules.TargetHudModule;
import vexora.modules.AmbianceModule;
import vexora.ui.screen.VexoraTitleScreen;
import vexora.ui.screen.VexoraSplashScreen;

public class VexoraClient implements ClientModInitializer {
    public static final ModuleManager MODULES = new ModuleManager();
    public static final ConfigManager CONFIG = new ConfigManager(MODULES);
    public static Setting.Mode theme, surface, profile;
    public static Setting.Color accent;
    public static Setting.Slider opacity;
    public static KeyBinding openKey;
    private static HudModule hudModule;
    private static TargetHudModule targetHudModule;
    private static AmbianceModule ambianceModule;
    private static String loadedProfile;

    @Override
    public void onInitializeClient() {
        MODULES.add(new FullBrightModule());
        ambianceModule = MODULES.add(new AmbianceModule());
        hudModule = MODULES.add(new HudModule());
        targetHudModule = MODULES.add(new TargetHudModule());

        Module gui = MODULES.add(new Module("Click GUI", Category.UTILS, false));
        theme = gui.add(new Setting.Mode("Theme", ThemeManager.ORANGE, ThemeManager.VIOLET, ThemeManager.RED,
                ThemeManager.CLASSIC, ThemeManager.GLASS, ThemeManager.CUSTOM));
        surface = gui.add(new Setting.Mode("Surface", ThemeManager.CLASSIC, ThemeManager.GLASS));
        accent = gui.add(new Setting.Color("Custom Accent", 0xFFFF8426));
        accent.visible = () -> theme.value.equals("Custom");
        opacity = gui.add(new Setting.Slider("Panel Opacity", 0.9, 0.3, 1));
        profile = gui.add(new Setting.Mode("Profile", ConfigManager.PROFILES.toArray(new String[0])));

        loadedProfile = CONFIG.activeProfile();
        CONFIG.load(loadedProfile);
        profile.load(new com.google.gson.JsonPrimitive(loadedProfile));

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.vexora.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("vexora", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new ClickGui());
            }
            if (MODULES.tick(mc)) save();
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> save());
        HudElementRegistry.addLast(Identifier.of("vexora", "hud"), (ctx, tick) -> MODULES.renderHud(ctx));

        // Use Fabric's supported screen events instead of a fragile Screen Mixin.
        // This avoids hard-coding Minecraft method descriptors that can break startup.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                client.execute(() -> {
                    if (client.currentScreen instanceof TitleScreen) client.setScreen(new VexoraSplashScreen());
                });
                return;
            }
            if (!(screen instanceof ChatScreen)) return;
            ScreenMouseEvents.beforeMouseClick(screen).register((current, click) -> {
                if (click.button() != GLFW.GLFW_MOUSE_BUTTON_1) return;
                if (hudModule != null && hudModule.editorClick(click.x(), click.y())) return;
                if (targetHudModule != null) targetHudModule.editorClick(click.x(), click.y());
            });
            ScreenMouseEvents.beforeMouseDrag(screen).register((current, click, dx, dy) -> {
                if (hudModule != null && hudModule.isEditorDragging()) {
                    hudModule.editorDrag(click.x(), click.y());
                }
                if (targetHudModule != null && targetHudModule.isEditorDragging()) {
                    targetHudModule.editorDrag(click.x(), click.y());
                }
            });
            ScreenMouseEvents.beforeMouseRelease(screen).register((current, click) -> {
                if (hudModule != null) hudModule.editorRelease();
                if (targetHudModule != null) targetHudModule.editorRelease();
                save();
            });
            ScreenMouseEvents.beforeMouseScroll(screen).register((current, mouseX, mouseY, horizontal, vertical) -> {
                if (targetHudModule != null && targetHudModule.editorScroll(mouseX, mouseY, vertical)) save();
            });
        });
    }

    /** Saves the current profile; switches profile if the user picked another one. */
    public static void save() {
        CONFIG.save(loadedProfile);
        if (!profile.value.equals(loadedProfile)) {
            loadedProfile = profile.value;
            CONFIG.load(loadedProfile);
            profile.value = loadedProfile;
            CONFIG.save(loadedProfile);
        }
    }

    public static HudModule hud() { return hudModule; }
    public static TargetHudModule targetHud() { return targetHudModule; }
    public static AmbianceModule ambiance() { return ambianceModule; }

    public static Theme theme() {
        return ThemeManager.resolve(theme.value, accent.argb, surface.value, opacity.value);
    }
}
