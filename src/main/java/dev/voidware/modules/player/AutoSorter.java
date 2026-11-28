package dev.voidware.modules.player;

import dev.voidware.core.Category;
import java.util.ArrayList;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

public final class AutoSorter extends InventoryAutomation {
    public AutoSorter() { super("auto_sorter", "AutoSorter", "Sort the main inventory by item ID; keep hotbar, armor and item components unchanged.", Category.PLAYER); }
    @Override protected void arrange(ServerPlayer player) {
        if (player.tickCount % 20 != 0) return;
        var items = new ArrayList<@NonNull ItemStack>();
        for (int slot = 9; slot < 36; slot++) items.add(player.getInventory().getItem(slot));
        items.sort((first, second) -> {
            String a = first.isEmpty() ? "~" : BuiltInRegistries.ITEM.getKey(first.getItem()).toString();
            String b = second.isEmpty() ? "~" : BuiltInRegistries.ITEM.getKey(second.getItem()).toString();
            int order = a.compareTo(b);
            return order != 0 ? order : Integer.compare(second.getCount(), first.getCount());
        });
        for (int slot = 9; slot < 36; slot++) player.getInventory().setItem(slot, Objects.requireNonNull(items.get(slot - 9)));
    }
}
