package dev.voidware.modules.combat;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.BooleanSetting;
import dev.voidware.setting.IntegerSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

public final class AutoClicker extends Module {
    private final Minecraft mc = Minecraft.getInstance();
    private final IntegerSetting cps = setting(new IntegerSetting("cps", "Clicks per second", 8, 1, 20));
    private final BooleanSetting cooldown = setting(new BooleanSetting("cooldown", "Wait for attack cooldown", true));
    private long nextAttack;
    public AutoClicker() { super("auto_clicker", "AutoClicker", "Repeat attacks on the pointed entity while Attack is held.", Category.COMBAT, true); }
    @Override public void tick() {
        if (dev.voidware.modules.movement.Freecam.camera() != null) return;
        var player = mc.player;
        var gameMode = mc.gameMode;
        var target = mc.crosshairPickEntity;
        long now = System.nanoTime();
        if (player == null || gameMode == null || target == null || mc.screen != null
                || !mc.options.keyAttack.isDown() || now < nextAttack || player.isUsingItem()) return;
        if (cooldown.get() && player.getAttackStrengthScale(0) < 1) return;
        gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND);
        nextAttack = now + 1_000_000_000L / cps.get();
    }
    @Override protected void onDisable() { nextAttack = 0; }
}
