package dev.voidware.modules.player;

import dev.voidware.core.Category;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public final class AutoArmor extends InventoryAutomation {
    public AutoArmor() { super("auto_armor", "AutoArmor", "Equip stronger armor by protection and durability; preserve binding curses and equipped elytra.", Category.PLAYER); }
    @Override protected void arrange(ServerPlayer player) {
        for (int i = 0; i < 36; i++) {
            var candidate = player.getInventory().getItem(i);
            var equipment = candidate.get(DataComponents.EQUIPPABLE);
            if (equipment == null || equipment.slot().getType() != EquipmentSlot.Type.HUMANOID_ARMOR || candidate.getCount() != 1) continue;
            var current = player.getItemBySlot(equipment.slot());
            if (current.is(Items.ELYTRA) || EnchantmentHelper.has(current, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)
                    || EnchantmentHelper.has(candidate, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) continue;
            if (score(candidate, player) <= 0 || score(candidate, player) <= score(current, player)) continue;
            player.setItemSlot(equipment.slot(), candidate);
            player.getInventory().setItem(i, current);
            return; // NOPMD AvoidBranchingStatementAsLastInLoop - one inventory transaction per update.
        }
    }
    private static double score(ItemStack stack, ServerPlayer player) {
        if (stack.isEmpty()) return -1;
        double result = 0;
        var modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (modifiers == null) modifiers = ItemAttributeModifiers.EMPTY;
        for (var entry : modifiers.modifiers()) {
            if (entry.attribute().equals(Attributes.ARMOR)) result += entry.modifier().amount();
            if (entry.attribute().equals(Attributes.ARMOR_TOUGHNESS)) result += entry.modifier().amount() * .1;
        }
        var protection = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION);
        result += EnchantmentHelper.getItemEnchantmentLevel(protection, stack) * .75;
        return result + (stack.isDamageableItem() ? (stack.getMaxDamage() - stack.getDamageValue()) / (double) stack.getMaxDamage() * .01 : 0);
    }
}
