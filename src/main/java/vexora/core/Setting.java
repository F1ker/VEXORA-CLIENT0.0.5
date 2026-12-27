package vexora.core;

import com.google.gson.*;
import java.util.*;
import java.util.function.BooleanSupplier;

public abstract class Setting {
    public final String name;
    /** The menu shows the setting only while this returns true. */
    public BooleanSupplier visible = () -> true;

    protected Setting(String name) { this.name = name; }

    public abstract JsonElement save();
    /** Throws a RuntimeException for a value of the wrong type; the current value is then kept. */
    public abstract void load(JsonElement e);
    public abstract void reset();

    static boolean bool(JsonElement e) {
        if (!e.getAsJsonPrimitive().isBoolean()) throw new IllegalArgumentException("not a boolean");
        return e.getAsBoolean();
    }

    public static class Toggle extends Setting {
        private final boolean initial;
        public boolean value;
        public Toggle(String n, boolean v) { super(n); value = initial = v; }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { value = bool(e); }
        public void reset() { value = initial; }
    }

    public static class Slider extends Setting {
        public final double min, max;
        private final double initial;
        public double value;
        public Slider(String n, double v, double min, double max) {
            super(n);
            if (!(min < max)) throw new IllegalArgumentException("bad range: " + n);
            this.min = min;
            this.max = max;
            set(v);
            initial = value;
        }
        public void set(double v) {
            if (Double.isFinite(v)) value = Math.round(Math.max(min, Math.min(max, v)) * 100) / 100.0;
        }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) {
            double v = e.getAsDouble();
            if (!Double.isFinite(v)) throw new IllegalArgumentException("not a number");
            set(v);
        }
        public void reset() { value = initial; }
    }

    public static class Color extends Setting {
        private final int initial;
        public int argb;
        public Color(String n, int v) { super(n); argb = initial = v; }
        public JsonElement save() { return new JsonPrimitive(argb); }
        public void load(JsonElement e) { argb = e.getAsInt(); }
        public void reset() { argb = initial; }
    }

    public static class Mode extends Setting {
        public final List<String> options;
        public String value;
        public Mode(String n, String... o) {
            super(n);
            if (o == null || o.length == 0) throw new IllegalArgumentException("mode needs at least one option: " + n);
            LinkedHashSet<String> unique = new LinkedHashSet<>();
            for (String option : o) {
                if (option == null || option.isBlank()) throw new IllegalArgumentException("blank mode option: " + n);
                unique.add(option);
            }
            options = List.copyOf(unique);
            value = options.get(0);
        }
        public void next() { value = options.get((options.indexOf(value) + 1) % options.size()); }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) {
            String v = e.getAsString();
            if (!options.contains(v)) throw new IllegalArgumentException("unknown option: " + v);
            value = v;
        }
        public void reset() { value = options.get(0); }
    }

    public static class Multi extends Setting {
        public final List<String> options;
        public final Set<String> selected = new LinkedHashSet<>();
        public Multi(String n, String... o) {
            super(n);
            if (o == null) throw new IllegalArgumentException("null options: " + n);
            LinkedHashSet<String> unique = new LinkedHashSet<>();
            for (String option : o) {
                if (option == null || option.isBlank()) throw new IllegalArgumentException("blank multi option: " + n);
                unique.add(option);
            }
            options = List.copyOf(unique);
            selected.addAll(options);
        }
        public void flip(String o) {
            if (options.contains(o) && !selected.remove(o)) selected.add(o);
        }
        public JsonElement save() { JsonArray a = new JsonArray(); selected.forEach(a::add); return a; }
        public void load(JsonElement e) {
            Set<String> loaded = new LinkedHashSet<>();
            for (JsonElement x : e.getAsJsonArray()) {
                if (options.contains(x.getAsString())) loaded.add(x.getAsString());
            }
            selected.clear();
            selected.addAll(loaded);
        }
        public void reset() { selected.clear(); selected.addAll(options); }
    }

    public static class Key extends Setting {
        public int code = -1;
        public Key(String n) { super(n); }
        public JsonElement save() { return new JsonPrimitive(code); }
        public void load(JsonElement e) { code = e.getAsInt(); }
        public void reset() { code = -1; }
    }

    public static class Text extends Setting {
        private final String initial;
        public String value;
        public Text(String n, String v) { super(n); value = initial = v; }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { value = e.getAsString(); }
        public void reset() { value = initial; }
    }
}
