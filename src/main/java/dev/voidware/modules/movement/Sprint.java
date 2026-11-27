package dev.voidware.modules.movement;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.minecraft.client.Minecraft;

public final class Sprint extends Module {
    private final Minecraft mc = Minecraft.getInstance();
    public Sprint() { super("sprint", "Sprint", "Sprint while moving forward when hunger and terrain permit.", Category.MOVEMENT, true); }
    @Override public void tick() {
        if (dev.voidware.modules.combat.Criticals.running() && mc.options.keyAttack.isDown()) return;
        if (mc.screen == null && mc.player.input.hasForwardImpulse() && !mc.player.isCrouching()
                && !mc.player.horizontalCollision && mc.player.getFoodData().getFoodLevel() > 6) mc.player.setSprinting(true);
    }
    @Override protected void onDisable() { if (mc.player != null) mc.player.setSprinting(false); }
}
