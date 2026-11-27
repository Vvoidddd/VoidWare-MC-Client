package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.IntegerSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;

public final class ArmorAlert extends Module {
    private final IntegerSetting threshold = setting(new IntegerSetting("threshold", "Durability warning %", 15, 1, 90));
    private int cooldown;
    public ArmorAlert() { super("armor_alert", "ArmorAlert", "Warn when equipped armor is nearly broken, at most once every 15 seconds.", Category.PLAYER, false); }
    @Override public void tick() {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        if (cooldown > 0) { cooldown--; return; }
        for (var slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
            var stack = player.getItemBySlot(slot);
            if (stack.isDamageableItem() && (stack.getMaxDamage() - stack.getDamageValue()) * 100 / stack.getMaxDamage() <= threshold.get()) {
                player.displayClientMessage(Component.literal("VoidWare: " + stack.getHoverName().getString() + " is nearly broken"), true);
                cooldown = 300;
                return;
            }
        }
    }
    @Override protected void onDisable() { cooldown = 0; }
}
