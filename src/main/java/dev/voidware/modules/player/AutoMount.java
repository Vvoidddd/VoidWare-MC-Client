package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.modules.movement.ServerModule;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.Minecart;

public final class AutoMount extends ServerModule {
    public AutoMount() { super("auto_mount", "AutoMount", "Mount a nearby empty boat, rideable minecart or tamed saddled horse while empty-handed.", Category.PLAYER); }
    @Override protected boolean shouldUpdate() { return mc.screen == null && dev.voidware.modules.movement.Freecam.camera() == null; }
    @Override protected void update(ServerPlayer player) {
        if (player.tickCount % 10 != 0 || player.isPassenger() || player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()) return;
        for (var entity : player.level().getEntities(player, player.getBoundingBox().inflate(3))) {
            boolean rideable = entity instanceof AbstractBoat || entity instanceof Minecart
                    || entity instanceof AbstractHorse horse && horse.isTamed() && horse.isSaddled() && !horse.isBaby();
            if (rideable && !entity.isVehicle() && player.distanceToSqr(entity) <= 9 && player.hasLineOfSight(entity)) {
                entity.interact(player, InteractionHand.MAIN_HAND); return;
            }
        }
    }
}
