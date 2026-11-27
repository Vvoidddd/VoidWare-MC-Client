package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;

public final class SafeWalk extends Module {
    private static volatile boolean running;
    public SafeWalk() { super("safe_walk", "SafeWalk", "Prevent walking off block edges while grounded.", Category.MOVEMENT, true); }
    public static boolean running() { return running; }
    @Override protected void onEnable() { running = true; }
    @Override protected void onDisable() { running = false; }
}
