package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.IntegerSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

public final class AutoEXP extends Module {
    private final IntegerSetting interval = setting(new IntegerSetting("interval", "Ticks between bottles", 4, 2, 40));
    private int cooldown;
    public AutoEXP() { super("auto_exp", "AutoEXP", "Throw the experience bottles held in your main hand at a controlled rate.", Category.PLAYER, true); }
    @Override public void tick() {
        var mc = Minecraft.getInstance(); var player = mc.player; var gameMode = mc.gameMode;
        if (player == null || gameMode == null || mc.screen != null || dev.voidware.modules.movement.Freecam.camera() != null) return;
        if (cooldown > 0) { cooldown--; return; }
        if (player.isUsingItem() || !player.getMainHandItem().is(Items.EXPERIENCE_BOTTLE)) return;
        gameMode.useItem(player, InteractionHand.MAIN_HAND); cooldown = interval.get();
    }
    @Override protected void onDisable() { cooldown = 0; }
}
