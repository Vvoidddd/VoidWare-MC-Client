package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.modules.movement.Freecam;
import dev.voidware.modules.movement.ServerModule;
import net.minecraft.server.level.ServerPlayer;

/** Shared pause and cursor rules for authoritative, lossless inventory operations. */
abstract class InventoryAutomation extends ServerModule {
    protected InventoryAutomation(String id, String name, String description, Category category) { super(id, name, description, category); }
    @Override protected boolean shouldUpdate() {
        var player = mc.player;
        return player != null && mc.screen == null && Freecam.camera() == null && !player.isUsingItem()
                && player.containerMenu == player.inventoryMenu && player.containerMenu.getCarried().isEmpty();
    }
    @Override protected final void update(ServerPlayer player) {
        // A menu can open between the client tick and this queued server operation.
        if (!shouldUpdate() || player.containerMenu != player.inventoryMenu || !player.containerMenu.getCarried().isEmpty() || player.isUsingItem()) return;
        if (player.tickCount % 5 == 0) {
            arrange(player);
            player.getInventory().setChanged();
            player.inventoryMenu.broadcastChanges();
        }
    }
    protected abstract void arrange(ServerPlayer player);
}
