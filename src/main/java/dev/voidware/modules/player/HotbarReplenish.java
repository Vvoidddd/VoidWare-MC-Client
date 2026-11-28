package dev.voidware.modules.player;

import dev.voidware.core.Category;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class HotbarReplenish extends InventoryAutomation {
    public HotbarReplenish() { super("hotbar_replenish", "HotbarReplenish", "Top up half-empty hotbar stacks from matching inventory items without moving other stacks.", Category.PLAYER); }
    @Override protected void arrange(ServerPlayer player) {
        var inventory = player.getInventory();
        for (int hotbar = 0; hotbar < 9; hotbar++) {
            var target = inventory.getItem(hotbar);
            if (target.isEmpty() || !target.isStackable() || target.getCount() > target.getMaxStackSize() / 2) continue;
            for (int slot = 9; slot < 36; slot++) {
                var donor = inventory.getItem(slot);
                if (donor.isEmpty() || !ItemStack.isSameItemSameComponents(target, donor)) continue;
                int amount = Math.min(donor.getCount(), target.getMaxStackSize() - target.getCount());
                target.grow(amount); donor.shrink(amount);
                return; // NOPMD AvoidBranchingStatementAsLastInLoop - one inventory transaction per update.
            }
        }
    }
}
