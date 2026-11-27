package dev.voidware.world;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

/** The sole gateway for queued changes to the integrated server. */
public final class LocalWorld {
    private LocalWorld() { }

    public static boolean allowed(Minecraft client) {
        var server = client.getSingleplayerServer();
        return client.player != null && client.level != null && server != null
                && client.hasSingleplayerServer() && !server.isPublished();
    }

    public static void execute(Minecraft client, Consumer<ServerPlayer> action) {
        var server = client.getSingleplayerServer();
        var clientPlayer = client.player;
        var level = client.level;
        if (server == null || clientPlayer == null || level == null || !allowed(client)) return;
        var uuid = clientPlayer.getUUID();
        server.execute(() -> {
            if (client.getSingleplayerServer() != server || client.level != level
                    || server.isPublished() || server.isStopped()) return;
            var player = server.getPlayerList().getPlayer(uuid);
            if (player != null && player.level().dimension().equals(level.dimension())) action.accept(player);
        });
    }

    /** Only call from the integrated server thread. */
    public static @Nullable ServerPlayer player(Minecraft client) {
        var server = client.getSingleplayerServer();
        if (server == null || !server.isSameThread()) {
            throw new IllegalStateException("Integrated server thread required");
        }
        var player = client.player;
        return player == null ? null : server.getPlayerList().getPlayer(player.getUUID());
    }
}
