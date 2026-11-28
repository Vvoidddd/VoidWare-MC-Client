package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.mixin.gameplay.FishingHookAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

public final class AutoFish extends Module {
    private int cooldown;
    public AutoFish() { super("auto_fish", "AutoFish", "Cast the held fishing rod and reel in your own bobber when a bite is detected.", Category.PLAYER, true); }
    @Override public void tick() {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        var gameMode = mc.gameMode;
        if (player == null || gameMode == null || mc.screen != null || dev.voidware.modules.movement.Freecam.camera() != null) return;
        if (cooldown > 0) { cooldown--; return; }
        if (!player.getMainHandItem().is(Items.FISHING_ROD) || player.isUsingItem()) return;
        var hook = player.fishing;
        if (hook == null || ((FishingHookAccessor) hook).voidware$biting()) {
            gameMode.useItem(player, InteractionHand.MAIN_HAND);
            player.swing(InteractionHand.MAIN_HAND);
            cooldown = 20;
        }
    }
    @Override protected void onDisable() { cooldown = 0; }
}
