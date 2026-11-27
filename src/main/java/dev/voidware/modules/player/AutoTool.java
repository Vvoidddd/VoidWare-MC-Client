package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;

public final class AutoTool extends Module {
    public AutoTool() { super("auto_tool", "AutoTool", "Select the fastest hotbar tool for the block you are mining.", Category.PLAYER, true); }
    @Override public void tick() {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        var level = mc.level;
        if (player == null || level == null || mc.screen != null || player.isUsingItem()
                || !mc.options.keyAttack.isDown() || !(mc.hitResult instanceof BlockHitResult hit)
                || dev.voidware.modules.movement.Freecam.camera() != null) return;
        var state = level.getBlockState(hit.getBlockPos());
        int best = player.getInventory().getSelectedSlot();
        float speed = player.getInventory().getItem(best).getDestroySpeed(state);
        for (int i = 0; i < 9; i++) {
            var stack = player.getInventory().getItem(i);
            if (stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage() - 1) continue;
            float candidate = stack.getDestroySpeed(state);
            if (candidate > speed) { best = i; speed = candidate; }
        }
        player.getInventory().setSelectedSlot(best);
    }
}
