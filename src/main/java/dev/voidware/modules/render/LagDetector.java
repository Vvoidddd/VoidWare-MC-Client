package dev.voidware.modules.render;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.hud.ServerMetrics;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class LagDetector extends Module {
    private boolean warned;
    public LagDetector() { super("lag_detector", "LagDetector", "Warn when server time updates stop for five seconds; clear the alert when updates resume.", Category.MISC, false); }
    @Override public void tick() {
        var mc = Minecraft.getInstance(); var player = mc.player;
        if (player == null || mc.screen != null || mc.isPaused()) return;
        boolean silent = ServerMetrics.silentMillis(System.nanoTime()) >= 5000;
        if (silent && !warned) player.displayClientMessage(Component.literal("VoidWare: server time updates have stopped"), true);
        if (!silent && warned) player.displayClientMessage(Component.literal("VoidWare: server updates resumed"), true);
        warned = silent;
    }
    @Override protected void onDisable() { warned = false; }
}
