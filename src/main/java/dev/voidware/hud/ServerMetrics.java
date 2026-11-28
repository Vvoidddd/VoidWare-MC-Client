package dev.voidware.hud;

/** Estimate TPS from successive server game-time packets; never invent a reading before two samples. */
public final class ServerMetrics {
    private static long lastTime, lastTicks;
    private static double tps = Double.NaN;
    private ServerMetrics() { }
    public static void reset() { lastTime = 0; lastTicks = 0; tps = Double.NaN; }
    public static void sample(long ticks, long now) {
        if (lastTime != 0 && now > lastTime && ticks > lastTicks)
            tps = Math.clamp((ticks - lastTicks) * 1_000_000_000.0 / (now - lastTime), 0, 20);
        else tps = Double.NaN;
        lastTicks = ticks; lastTime = now;
    }
    public static double tps() { return tps; }
    public static long silentMillis(long now) { return lastTime == 0 ? 0 : Math.max(0, (now - lastTime) / 1_000_000); }
}
