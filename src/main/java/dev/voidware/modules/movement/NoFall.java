package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import java.util.UUID;

public final class NoFall extends Module {
    private static volatile IntegratedServer server;
    private static volatile UUID playerId;
    public NoFall() { super("no_fall", "NoFall", "Prevent fall damage for your player on the integrated server.", Category.MOVEMENT, true); }
    @Override protected void onEnable() {
        var mc = Minecraft.getInstance();
        playerId = mc.player.getUUID();
        server = mc.getSingleplayerServer();
    }
    @Override protected void onDisable() { server = null; playerId = null; }
    public static boolean protects(ServerPlayer player) {
        var current = server;
        return current != null && !current.isPublished() && player.getUUID().equals(playerId)
                && current.getPlayerList().getPlayer(player.getUUID()) == player;
    }
}
