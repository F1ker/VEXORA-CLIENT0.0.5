package vexora.modules;

import vexora.core.Category;
import vexora.core.Module;
import vexora.core.Setting;

/** Client-side fog and atmosphere controls. */
public final class AmbianceModule extends Module {
    public final Setting.Toggle fog = add(new Setting.Toggle("Custom Fog", false));
    public final Setting.Slider fogDensity = add(new Setting.Slider("Fog Density", 0.65, 0.05, 1.5));
    public final Setting.Color fogColor = add(new Setting.Color("Fog Color", 0xFF526B9A));
    public final Setting.Color skyColor = add(new Setting.Color("Sky Color", 0xFF111A38));
    public final Setting.Mode skyPreset = add(new Setting.Mode("Sky Preset", "Abyss", "Aurora", "Caustics", "Space", "Vanilla"));

    public AmbianceModule() { super("Ambiance", Category.VISUAL, true); }

    public int activeFogColor() {
        return switch (skyPreset.value) {
            case "Abyss" -> 0xFF17294F;
            case "Aurora" -> 0xFF315F78;
            case "Caustics" -> 0xFF287B91;
            case "Space" -> 0xFF17152F;
            case "Vanilla" -> fogColor.argb;
            default -> fogColor.argb;
        };
    }
}
