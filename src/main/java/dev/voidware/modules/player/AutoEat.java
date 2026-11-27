package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.IntegerSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class AutoEat extends Module {
    private final Minecraft mc = Minecraft.getInstance();
    private final IntegerSetting hunger = setting(new IntegerSetting("hunger", "Eat below food level", 16, 1, 20));
    private @Nullable LocalPlayer owner;
    private int previousSlot = -1;
    private int eatingSlot = -1;
    public AutoEat() { super("auto_eat", "AutoEat", "Eat safe food from the hotbar when hungry, then restore the selected slot.", Category.PLAYER, true); }
    @Override public void tick() {
        if (dev.voidware.modules.movement.Freecam.camera() != null) { if (owner != null) finish(); return; }
        var player = mc.player;
        var gameMode = mc.gameMode;
        if (player == null) { if (owner != null) finish(); return; }
        if (owner != null) {
            if (owner != player || mc.screen != null || player.getInventory().getSelectedSlot() != eatingSlot
                    || player.getFoodData().getFoodLevel() >= hunger.get() || !safeFood(player.getMainHandItem())) { finish(); return; }
            mc.options.keyUse.setDown(true);
            if (!player.isUsingItem() && gameMode != null) gameMode.useItem(player, InteractionHand.MAIN_HAND);
            return;
        }
        if (mc.screen != null || gameMode == null || player.isUsingItem() || player.isCreative()
                || player.getFoodData().getFoodLevel() >= hunger.get()) return;
        for (int slot = 0; slot < 9; slot++) {
            if (safeFood(player.getInventory().getItem(slot))) {
                owner = player;
                previousSlot = player.getInventory().getSelectedSlot();
                eatingSlot = slot;
                player.getInventory().setSelectedSlot(slot);
                mc.options.keyUse.setDown(true);
                gameMode.useItem(player, InteractionHand.MAIN_HAND);
                return;
            }
        }
    }
    private static boolean safeFood(ItemStack stack) {
        return stack.has(DataComponents.FOOD) && stack.has(DataComponents.CONSUMABLE)
                && !stack.is(Items.ROTTEN_FLESH) && !stack.is(Items.SPIDER_EYE) && !stack.is(Items.POISONOUS_POTATO)
                && !stack.is(Items.PUFFERFISH) && !stack.is(Items.CHICKEN) && !stack.is(Items.SUSPICIOUS_STEW);
    }
    private void finish() {
        var eatingPlayer = owner;
        var gameMode = mc.gameMode;
        if (eatingPlayer != null && eatingPlayer == mc.player && eatingPlayer.getInventory().getSelectedSlot() == eatingSlot) {
            if (gameMode != null && eatingPlayer.isUsingItem()) gameMode.releaseUsingItem(eatingPlayer);
            eatingPlayer.getInventory().setSelectedSlot(previousSlot);
        }
        mc.options.keyUse.setDown(mc.screen == null && PhysicalKeys.down(mc.options.keyUse));
        owner = null;
        previousSlot = eatingSlot = -1;
    }
    @Override protected void onDisable() { if (owner != null) finish(); }
}
