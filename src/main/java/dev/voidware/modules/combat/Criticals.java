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
        var player = mc.player;
        var target = mc.crosshairPickEntity;
        var gameMode = mc.gameMode;
        if (player == null || target == null || mc.screen != null || !mc.options.keyAttack.isDown()) return;
        if (player.onGround() && !player.isInWater() && !player.isPassenger()) {
            player.setSprinting(false);
            player.jumpFromGround();
        }
        if (gameMode != null && player.fallDistance > 0 && player.getDeltaMovement().y < 0
                && player.getAttackStrengthScale(0) >= 1) {
            gameMode.attack(player, target);
            player.swing(InteractionHand.MAIN_HAND);
        }
    }
}
