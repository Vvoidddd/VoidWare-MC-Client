package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

public final class AutoTotem extends Module {
    public AutoTotem() { super("auto_totem", "AutoTotem", "Move an available totem to the offhand, safely swapping its previous item.", Category.PLAYER, true); }
    @Override public void tick() {
        if (dev.voidware.modules.movement.Freecam.camera() != null) return;
        var mc = Minecraft.getInstance();
        var player = mc.player;
        var gameMode = mc.gameMode;
        if (player == null || mc.screen != null || gameMode == null || player.containerMenu != player.inventoryMenu
                || player.getOffhandItem().is(Items.TOTEM_OF_UNDYING) || player.isUsingItem()) return;
        for (int slot = 0; slot < 36; slot++) {
            if (player.getInventory().getItem(slot).is(Items.TOTEM_OF_UNDYING)) {
                gameMode.handleInventoryMouseClick(player.inventoryMenu.containerId, InventorySlots.playerMenuSlot(slot),
                        40, ClickType.SWAP, player);
                return;
            }
        }
    }
}
