package dev.voidware.modules.world;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.IntegerSetting;
import dev.voidware.world.LocalWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;

public final class Nuker extends Module {
    private final IntegerSetting radius = setting(new IntegerSetting("radius", "Radius", 1, 1, 3));
    public Nuker() {
        super("nuker", "Nuker", "Hold attack in Creative to clear blocks around the crosshair. Destructive.", Category.WORLD, true);
    }
    @Override public void tick() {
        var mc = Minecraft.getInstance();
        if (dev.voidware.VoidWareClient.active("freecam")) return;
        if (mc.screen != null || !mc.options.keyAttack.isDown() || !(mc.hitResult instanceof BlockHitResult hit)
                || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return;
        var center = hit.getBlockPos().immutable();
        int r = radius.get();
        LocalWorld.execute(mc, player -> {
            if (!active() || !player.isCreative() || player.blockPosition().distSqr(center) > 64) return;
            int broken = 0;
            for (var position : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
                var pos = java.util.Objects.requireNonNull(position);
                if (broken >= 32) break;
                var state = player.level().getBlockState(pos);
                if (!state.isAir() && state.getDestroySpeed(player.level(), pos) >= 0
                        && player.level().getBlockEntity(pos) == null && player.gameMode.destroyBlock(pos)) broken++;
            }
        });
    }
}
