package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import dev.voidware.setting.BooleanSetting;
import dev.voidware.setting.IntegerSetting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickType;
import org.jspecify.annotations.Nullable;

public final class AutoTool extends Module {
    private final BooleanSetting inventory = setting(new BooleanSetting("inventory", "Use main inventory tools", false));
    private final BooleanSetting restore = setting(new BooleanSetting("return", "Return to previous hotbar slot", true));
    private final IntegerSetting durability = setting(new IntegerSetting("min_durability", "Minimum remaining durability", 10, 1, 500));
    private @Nullable LocalPlayer owner;
    private int previous = -1;
    private int selected = -1;
    public AutoTool() { super("auto_tool", "AutoTool", "Select a suitable mining tool, protect durability and optionally use inventory tools or restore your previous slot.", Category.PLAYER, true); }
    @Override public void tick() {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        var level = mc.level;
        if (player == null || level == null || mc.screen != null || player.isUsingItem()
                || !mc.options.keyAttack.isDown() || !(mc.hitResult instanceof BlockHitResult hit)
                || dev.voidware.modules.movement.Freecam.camera() != null) { returnSlot(); return; }
        if (owner != player || selected != player.getInventory().getSelectedSlot()) {
            previous = -1; owner = player;
        }
        var state = level.getBlockState(hit.getBlockPos());
        int best = player.getInventory().getSelectedSlot();
        float speed = 1;
        int limit = inventory.get() && player.containerMenu == player.inventoryMenu
                && player.inventoryMenu.getCarried().isEmpty() ? 36 : 9;
        for (int i = 0; i < limit; i++) {
            var stack = player.getInventory().getItem(i);
            if (stack.isDamageableItem() && stack.getMaxDamage() - stack.getDamageValue() <= durability.get()) continue;
            if (state.requiresCorrectToolForDrops() && !stack.isCorrectToolForDrops(state)) continue;
            float candidate = stack.getDestroySpeed(state);
            if (candidate > speed) { best = i; speed = candidate; }
        }
        if (best >= 9) {
            var mode = mc.gameMode;
            if (mode == null) return;
            int slot = player.getInventory().getSelectedSlot();
            mode.handleInventoryMouseClick(player.inventoryMenu.containerId, best, slot, ClickType.SWAP, player);
            best = slot;
        }
        if (best != player.getInventory().getSelectedSlot() && previous < 0) previous = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(best);
        selected = best;
    }
    private void returnSlot() {
        var player = Minecraft.getInstance().player;
        if (restore.get() && player != null && player == owner && previous >= 0
                && player.getInventory().getSelectedSlot() == selected) player.getInventory().setSelectedSlot(previous);
        owner = null; previous = -1; selected = -1;
    }
    @Override protected void onDisable() { returnSlot(); }
}
