package vexora.core;

import com.google.gson.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;

public class ConfigManager {
    public static final List<String> PROFILES = List.of("default", "pvp", "build");
    private final Path dir = FabricLoader.getInstance().getConfigDir().resolve("vexora");
    private final ModuleManager manager;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ConfigManager(ModuleManager manager) { this.manager = manager; }

    public String activeProfile() {
        try {
            String name = Files.readString(dir.resolve("active.txt"))
                    .replace("\uFEFF", "").trim().toLowerCase(Locale.ROOT);
            return PROFILES.contains(name) ? name : "default";
        } catch (IOException e) {
            return "default";
        }
    }

    public void save(String profile) {
        if (!validProfile(profile)) throw new IllegalArgumentException("invalid profile name");
        JsonObject root = new JsonObject();
        root.addProperty("_schema", 1);
        for (Module m : manager.modules) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            for (Setting s : m.settings) o.add(s.name, s.save());
            root.add(m.name, o);
        }
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(profile + ".json");
            Path tmp = dir.resolve(profile + ".tmp");
            Files.writeString(tmp, gson.toJson(root));
            try {
                Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.writeString(dir.resolve("active.txt"), profile);
        } catch (IOException e) {
            System.err.println("[VEXORA] save failed: " + e);
        }
    }

    public void load(String profile) {
        if (!validProfile(profile)) throw new IllegalArgumentException("invalid profile name");
        Path file = dir.resolve(profile + ".json");
        if (!Files.exists(file)) return;
        JsonObject root;
        try {
            root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        } catch (IOException | RuntimeException e) {
            System.err.println("[VEXORA] unreadable config: " + e);
            backup(file);
            return;
        }
        boolean damaged = false;
        for (Module m : manager.modules) {
            if (!root.has(m.name)) continue;
            try {
                JsonObject o = root.getAsJsonObject(m.name);
                for (Setting s : m.settings) {
                    if (!o.has(s.name)) continue;
                    try {
                        s.load(o.get(s.name));
                    } catch (RuntimeException bad) {
                        damaged = true;
                        System.err.println("[VEXORA] bad value: " + m.name + " / " + s.name);
                    }
                }
                if (o.has("enabled")) m.setEnabled(Setting.bool(o.get("enabled")));
            } catch (RuntimeException bad) {
                damaged = true;
                System.err.println("[VEXORA] bad section: " + m.name);
            }
        }
        if (damaged) backup(file);
    }

    private static boolean validProfile(String profile) {
        return profile != null && profile.matches("[a-z0-9_-]{1,32}");
    }

    /** Keeps a copy of a damaged file before the next save overwrites it. */
    private void backup(Path file) {
        try {
            Files.copy(file, file.resolveSibling(file.getFileName() + ".broken-" + System.currentTimeMillis()));
        } catch (IOException e) {
            System.err.println("[VEXORA] backup failed: " + e);
        }
    }
}
