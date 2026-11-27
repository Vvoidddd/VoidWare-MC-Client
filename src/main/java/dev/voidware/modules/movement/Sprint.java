package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;

public final class Sprint extends Module {
    private final Minecraft mc = Minecraft.getInstance();
    public Sprint() { super("sprint", "Sprint", "Sprint while moving forward when hunger and terrain permit.", Category.MOVEMENT, true); }
    @Override public void tick() {
        if (dev.voidware.modules.combat.Criticals.running() && mc.options.keyAttack.isDown()) return;
        var player = mc.player;
        if (player != null && mc.screen == null && player.input.hasForwardImpulse() && !player.isCrouching()
                && !player.horizontalCollision && player.getFoodData().getFoodLevel() > 6) player.setSprinting(true);
    }
    @Override protected void onDisable() {
        var player = mc.player;
        if (player != null) player.setSprinting(false);
    }
}
