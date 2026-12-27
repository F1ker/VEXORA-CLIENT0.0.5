import com.google.gson.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import vexora.core.*;
import vexora.core.Module;
import vexora.ui.Geometry;
import vexora.ui.anim.Anim;
import vexora.ui.theme.*;

public class CoreTest {
    static int passed;
    static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
        passed++;
    }
    static boolean throwsError(Runnable r) {
        try { r.run(); return false; } catch (RuntimeException e) { return true; }
    }

    public static void run() {
        var slider = new Setting.Slider("s", 5, 0, 10);
        slider.set(99);
        check(slider.value == 10, "clamp");
        slider.set(Double.NaN);
        check(slider.value == 10, "NaN ignored");
        slider.reset();
        check(slider.value == 5, "slider reset");

        var toggle = new Setting.Toggle("t", true);
        check(throwsError(() -> toggle.load(new JsonPrimitive("no"))) && toggle.value, "bad toggle kept");
        var mode = new Setting.Mode("m", "a", "b");
        mode.next();
        check(throwsError(() -> mode.load(new JsonPrimitive("z"))) && mode.value.equals("b"), "bad mode kept");
        mode.reset();
        check(mode.value.equals("a"), "mode reset");
        check(throwsError(() -> new Setting.Mode("empty")), "empty mode rejected");
        check(throwsError(() -> new Setting.Multi("bad", "ok", "")), "blank multi option rejected");
        var multi = new Setting.Multi("x", "a", "b");
        multi.flip("zzz");
        multi.flip("a");
        var copy = new Setting.Multi("x", "a", "b");
        copy.load(multi.save());
        check(copy.selected.equals(java.util.Set.of("b")), "multi round trip");

        var manager = new ModuleManager();
        var broken = manager.add(new Module("Broken", Category.VISUAL, true) {
            @Override public void onTick(MinecraftClient mc) { throw new IllegalStateException("expected"); }
        });
        var good = manager.add(new Module("Good", Category.UTILS, true));
        check(throwsError(() -> manager.add(new Module("Good", Category.HUD, true))), "duplicate module");
        check(throwsError(() -> good.add(new Setting.Toggle("Keybind", false))), "duplicate setting");
        check(manager.in(Category.UTILS).size() == 1, "category filter");
        check(manager.find("Good").orElseThrow() == good && manager.find("missing").isEmpty(), "module lookup");

        broken.setEnabled(true);
        good.key.code = 65;
        InputUtil.down = true;
        check(manager.tick(MinecraftClient.getInstance()) && good.isEnabled(), "key toggles");
        check(!manager.tick(MinecraftClient.getInstance()) && good.isEnabled(), "held key toggles once");
        check(!broken.isEnabled(), "broken module disabled");
        good.resetSettings();
        check(good.key.code == -1, "module reset");
        check(Theme.alpha(0x123456, 2) == 0xFF123456, "alpha clamp");
        check(Theme.mix(0xFF000000, 0xFFFFFFFF, 0.5) == 0xFF808080, "mix");
        var classic = ThemeManager.resolve(ThemeManager.VIOLET, 0, ThemeManager.CLASSIC, 1);
        var glass = ThemeManager.resolve(ThemeManager.CUSTOM, 0xFF00FF00, ThemeManager.GLASS, 1);
        check(classic.accent() == 0xFF6C4CF1 && glass.accent() == 0xFF00FF00, "accent");
        check(glass.panel() >>> 24 < classic.panel() >>> 24, "glass is translucent");
        var anim = new Anim(100, 0);
        check(anim.toward(1, 1000) == 0 && anim.get(1100) == 1, "anim ends");
        double middle = anim.get(1050);
        check(anim.toward(0, 1050) == middle && anim.get(1150) == 0, "anim reverses smoothly");
        for (int r = 1; r < 8; r++) for (int i = 0; i < r; i++) {
            check(Geometry.inset(r, i) >= Geometry.inset(r, i + 1), "corner is monotonic");
        }
        System.out.println("Core tests passed: " + passed);
    }
}
