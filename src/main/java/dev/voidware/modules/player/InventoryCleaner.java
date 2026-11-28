package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.setting.BooleanSetting;
import dev.voidware.setting.StringSetting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class InventoryCleaner extends InventoryAutomation {
    private final StringSetting items = setting(new StringSetting("items", "Drop item IDs (comma separated)", "", 512));
    private final BooleanSetting hotbar = setting(new BooleanSetting("hotbar", "Include hotbar", false));
    private final BooleanSetting protect = setting(new BooleanSetting("protect", "Keep named, enchanted and damageable items", true));

    public InventoryCleaner() {
        super("inventory_cleaner", "InventoryCleaner", "Drop explicitly listed items, one stack at a time. Empty list does nothing; valuables are protected by default.", Category.PLAYER);
    }

    @Override protected void arrange(ServerPlayer player) {
        for (int slot = hotbar.get() ? 0 : 9; slot < 36; slot++) {
            var stack = player.getInventory().getItem(slot);
            if (stack.isEmpty() || protect.get() && (stack.has(DataComponents.CUSTOM_NAME) || stack.isEnchanted() || stack.isDamageableItem())) continue;
            var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            boolean listed = false;
            for (String entry : items.get().split(",")) {
                var candidate = Identifier.tryParse(java.util.Objects.requireNonNull(entry.trim()));
                if (java.util.Objects.equals(id, candidate)) { listed = true; break; }
            }
            if (!listed) continue;
            // Drop an actual item entity; never erase inventory contents if spawning fails.
            if (player.drop(stack.copy(), false) != null) player.getInventory().setItem(slot, ItemStack.EMPTY);
            return; // NOPMD AvoidBranchingStatementAsLastInLoop - one drop transaction per update.
        }
    }
}
