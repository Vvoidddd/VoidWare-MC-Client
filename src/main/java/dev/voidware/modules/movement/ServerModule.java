package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import java.util.UUID;

/** Server-thread state, paired with cleanup on the same server even after disconnect. */
public abstract class ServerModule extends Module {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(ServerModule.class);
    protected final Minecraft mc = Minecraft.getInstance();
    private IntegratedServer server;
    private UUID playerId;

    protected ServerModule(String id, String name, String description, Category category) {
        super(id, name, description, category, true);
    }

    @Override protected void onEnable() {
        server = mc.getSingleplayerServer();
        playerId = mc.player.getUUID();
    }

    @Override public final void tick() {
        var targetServer = server;
        var targetId = playerId;
        if (targetServer == null || targetServer != mc.getSingleplayerServer()) return;
        targetServer.execute(() -> {
            var player = targetServer.getPlayerList().getPlayer(targetId);
            if (active() && targetServer == mc.getSingleplayerServer() && !targetServer.isPublished() && player != null) {
                try { update(player); }
                catch (RuntimeException error) {
                    LOGGER.error("Server module {} failed", id(), error);
                    mc.execute(() -> setEnabled(false));
                }
            }
        });
    }

    @Override protected final void onDisable() {
        var targetServer = server;
        var targetId = playerId;
        server = null;
        playerId = null;
        if (targetServer != null) targetServer.execute(() -> {
            var player = targetServer.getPlayerList().getPlayer(targetId);
            if (player != null) {
                try { restore(player); }
                catch (RuntimeException error) { LOGGER.error("Could not restore server module {}", id(), error); }
            }
        });
    }

    protected abstract void update(ServerPlayer player);
    protected void restore(ServerPlayer player) { }
}
