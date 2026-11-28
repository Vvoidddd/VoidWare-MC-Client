package dev.voidware.modules.combat;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.IntegerSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

public final class BowSpam extends Module {
    private final IntegerSetting draw = setting(new IntegerSetting("draw", "Bow draw ticks", 5, 3, 20));
    private boolean drawing;
    public BowSpam() { super("bow_spam", "BowSpam", "Repeatedly draw and release a held bow; arrows and durability are consumed normally.", Category.COMBAT, true); }
    @Override public void tick() {
        var mc = Minecraft.getInstance(); var player = mc.player; var gameMode = mc.gameMode;
        if (player == null || gameMode == null) { drawing = false; return; }
        if (mc.screen != null || dev.voidware.modules.movement.Freecam.camera() != null || !player.getMainHandItem().is(Items.BOW)) { stop(); return; }
        if (drawing && player.isUsingItem() && player.getTicksUsingItem() >= draw.get()) { stop(); }
        else if (!player.isUsingItem()) {
            gameMode.useItem(player, InteractionHand.MAIN_HAND); drawing = player.isUsingItem();
            if (drawing) mc.options.keyUse.setDown(true);
        }
    }
    private void stop() {
        var mc = Minecraft.getInstance(); var player = mc.player; var mode = mc.gameMode;
        if (drawing && player != null && mode != null && (player.getUseItem().is(Items.BOW) || !player.isUsingItem())) {
            if (player.isUsingItem()) mode.releaseUsingItem(player);
            mc.options.keyUse.setDown(dev.voidware.modules.player.PhysicalKeys.down(mc.options.keyUse));
        }
        drawing = false;
    }
    @Override protected void onDisable() { stop(); }
}
