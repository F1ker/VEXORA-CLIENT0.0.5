package vexora.ui.anim;

/** Frame-rate independent transition between two values with cubic ease-out. */
public final class Anim {
    private final long duration;
    private double from, to;
    private long start;

    public Anim(long durationMs, double initial) {
        duration = Math.max(1, durationMs);
        from = to = initial;
    }

    public double get(long now) {
        double t = Math.max(0, Math.min(1, (now - start) / (double) duration));
        double left = 1 - t;
        return from + (to - from) * (1 - left * left * left);
    }

    /** Starts moving toward the target from wherever the value is now. */
    public double toward(double target, long now) {
        if (target != to) {
            from = get(now);
            to = target;
            start = now;
        }
        return get(now);
    }
}
