package dev.voidware.modules.combat;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class TriggerBot extends Module {
    public TriggerBot() { super("trigger_bot", "TriggerBot", "Attack a visible mob under the crosshair when the attack cooldown is full.", Category.COMBAT, true); }
    @Override public void tick() {
        var mc = Minecraft.getInstance(); var player = mc.player; var gameMode = mc.gameMode;
        if (player == null || gameMode == null || mc.screen != null || dev.voidware.modules.movement.Freecam.camera() != null
                || player.isUsingItem() || player.getAttackStrengthScale(0) < 1 || !(mc.crosshairPickEntity instanceof LivingEntity target)
                || target instanceof Player || !target.isAlive() || !player.hasLineOfSight(target)
                || player.distanceToSqr(target) > player.entityInteractionRange() * player.entityInteractionRange()) return;
        gameMode.attack(player, target); player.swing(InteractionHand.MAIN_HAND);
    }
}
