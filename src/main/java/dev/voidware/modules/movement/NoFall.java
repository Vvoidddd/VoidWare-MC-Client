package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public final class NoFall extends Module {
    private static volatile @Nullable IntegratedServer server;
    private static volatile @Nullable UUID playerId;
    public NoFall() { super("no_fall", "NoFall", "Prevent fall damage for your player on the integrated server.", Category.MOVEMENT, true); }
    @Override protected void onEnable() {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        var currentServer = mc.getSingleplayerServer();
        if (player == null || currentServer == null) throw new IllegalStateException("NoFall requires a local world");
        playerId = player.getUUID();
        server = currentServer;
    }
    @Override protected void onDisable() { server = null; playerId = null; }
    public static boolean protects(ServerPlayer player) {
        var current = server;
        return current != null && !current.isPublished() && player.getUUID().equals(playerId)
                && current.getPlayerList().getPlayer(player.getUUID()) == player;
    }
}
