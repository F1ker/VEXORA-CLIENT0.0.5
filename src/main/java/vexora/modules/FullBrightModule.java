package vexora.modules;

import net.minecraft.client.MinecraftClient;
import vexora.core.Category;
import vexora.core.Module;

/** Brightness-only FullBright. It does not apply the Night Vision status effect. */
public class FullBrightModule extends Module {
    private Double previousGamma;

    public FullBrightModule() { super("FullBright", Category.VISUAL, true); }

    @Override
    protected void onEnable(MinecraftClient mc) {
        if (mc != null) {
            previousGamma = mc.options.getGamma().getValue();
            mc.options.getGamma().setValue(1.0);
        }
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc != null && mc.options.getGamma().getValue() < 1.0) {
            mc.options.getGamma().setValue(1.0);
        }
    }

    @Override
    protected void onDisable(MinecraftClient mc) {
        if (mc != null && previousGamma != null) {
            mc.options.getGamma().setValue(previousGamma);
        }
        previousGamma = null;
    }
}
