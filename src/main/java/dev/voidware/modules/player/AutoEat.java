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

public final class AutoEat extends Module {
    private final Minecraft mc = Minecraft.getInstance();
    private final IntegerSetting hunger = setting(new IntegerSetting("hunger", "Eat below food level", 16, 1, 20));
    private LocalPlayer owner;
    private int previousSlot = -1;
    private int eatingSlot = -1;
    public AutoEat() { super("auto_eat", "AutoEat", "Eat safe food from the hotbar when hungry, then restore the selected slot.", Category.PLAYER, true); }
    @Override public void tick() {
        if (dev.voidware.modules.movement.Freecam.camera() != null) { if (owner != null) finish(); return; }
        var player = mc.player;
        if (owner != null) {
            if (owner != player || mc.screen != null || player.getInventory().getSelectedSlot() != eatingSlot
                    || player.getFoodData().getFoodLevel() >= hunger.get() || !safeFood(player.getMainHandItem())) { finish(); return; }
            mc.options.keyUse.setDown(true);
            if (!player.isUsingItem() && mc.gameMode != null) mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
            return;
        }
        if (mc.screen != null || mc.gameMode == null || player.isUsingItem() || player.isCreative()
                || player.getFoodData().getFoodLevel() >= hunger.get()) return;
        for (int slot = 0; slot < 9; slot++) {
            if (safeFood(player.getInventory().getItem(slot))) {
                owner = player;
                previousSlot = player.getInventory().getSelectedSlot();
                eatingSlot = slot;
                player.getInventory().setSelectedSlot(slot);
                mc.options.keyUse.setDown(true);
                mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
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
        if (owner == mc.player && owner != null && owner.getInventory().getSelectedSlot() == eatingSlot) {
            if (mc.gameMode != null && owner.isUsingItem()) mc.gameMode.releaseUsingItem(owner);
            owner.getInventory().setSelectedSlot(previousSlot);
        }
        mc.options.keyUse.setDown(mc.screen == null && PhysicalKeys.down(mc.options.keyUse));
        owner = null;
        previousSlot = eatingSlot = -1;
    }
    @Override protected void onDisable() { if (owner != null) finish(); }
}
