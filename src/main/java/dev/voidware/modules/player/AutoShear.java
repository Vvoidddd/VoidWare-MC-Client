package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.modules.movement.ServerModule;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.Items;

public final class AutoShear extends ServerModule {
    public AutoShear() { super("auto_shear", "AutoShear", "Use held shears on nearby visible adult sheep; respects normal durability and drops.", Category.PLAYER); }
    @Override protected boolean shouldUpdate() { return mc.screen == null && dev.voidware.modules.movement.Freecam.camera() == null; }
    @Override protected void update(ServerPlayer player) {
        if (player.tickCount % 10 != 0 || !player.getMainHandItem().is(Items.SHEARS) || player.isUsingItem()) return;
        for (var sheep : player.level().getEntitiesOfClass(Sheep.class, player.getBoundingBox().inflate(3))) {
            if (sheep.readyForShearing() && player.hasLineOfSight(sheep) && player.distanceToSqr(sheep) <= 9) {
                sheep.interact(player, InteractionHand.MAIN_HAND); return;
            }
        }
    }
}
