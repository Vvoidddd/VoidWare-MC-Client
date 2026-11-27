package dev.voidware.modules.combat;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

public final class Criticals extends Module {
    private static volatile boolean running;
    public Criticals() { super("criticals", "Criticals", "Jump while holding Attack on an entity and wait for the falling critical window.", Category.COMBAT, true); }
    public static boolean running() { return running; }
    @Override protected void onEnable() { running = true; }
    @Override protected void onDisable() { running = false; }
    @Override public void tick() {
        if (dev.voidware.modules.movement.Freecam.camera() != null) return;
        var mc = Minecraft.getInstance();
        if (mc.screen == null && mc.options.keyAttack.isDown() && mc.crosshairPickEntity != null
                && mc.player.onGround() && !mc.player.isInWater() && !mc.player.isPassenger()) {
            mc.player.setSprinting(false);
            mc.player.jumpFromGround();
        }
        if (mc.screen == null && mc.options.keyAttack.isDown() && mc.crosshairPickEntity != null
                && mc.gameMode != null && mc.player.fallDistance > 0 && mc.player.getDeltaMovement().y < 0
                && mc.player.getAttackStrengthScale(0) >= 1) {
            mc.gameMode.attack(mc.player, mc.crosshairPickEntity);
            mc.player.swing(InteractionHand.MAIN_HAND);
        }
    }
}
