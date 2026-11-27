package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.FluidTags;

public final class Jesus extends Module {
    private final Minecraft mc = Minecraft.getInstance();
    public Jesus() { super("jesus", "Jesus", "Stay at the water surface. Hold Sneak to submerge; does not protect from lava.", Category.MOVEMENT, true); }
    @Override public void tick() {
        var player = mc.player;
        var level = mc.level;
        if (player == null || level == null) return;
        if (!player.isShiftKeyDown() && player.isInWater() && !player.isUnderWater()
                && level.getFluidState(player.blockPosition()).is(FluidTags.WATER)) {
            var velocity = player.getDeltaMovement();
            player.setDeltaMovement(velocity.x, Math.max(velocity.y, 0.08), velocity.z);
        }
    }
}
