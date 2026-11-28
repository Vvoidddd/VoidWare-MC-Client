package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;

public final class Parkour extends Module {
    public Parkour() { super("parkour", "Parkour", "Jump when moving forward toward an unsupported edge; sneaking suppresses jumps.", Category.MOVEMENT, true); }
    @Override public void tick() {
        var mc = Minecraft.getInstance(); var player = mc.player; var level = mc.level;
        if (player == null || level == null || mc.screen != null || Freecam.camera() != null || !player.onGround()
                || !player.input.hasForwardImpulse() || player.isCrouching() || player.isInWater() || player.isInLava()) return;
        double yaw = Math.toRadians(player.getYRot());
        if (level.noCollision(player, player.getBoundingBox().move(-Math.sin(yaw) * .65, -.2, Math.cos(yaw) * .65))) player.jumpFromGround();
    }
}
