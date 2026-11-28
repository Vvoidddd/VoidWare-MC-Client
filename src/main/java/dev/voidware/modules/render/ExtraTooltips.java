package dev.voidware.modules.render;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

public final class ExtraTooltips extends Module {
    public ExtraTooltips() {
        super("extra_tooltips", "ExtraTooltips", "Show registry IDs, stack limits and exact durability in item tooltips.", Category.RENDER, false);
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (!active()) return;
            lines.add(Component.literal("ID: " + BuiltInRegistries.ITEM.getKey(stack.getItem())));
            lines.add(Component.literal("Stack limit: " + stack.getMaxStackSize()));
            if (stack.isDamageableItem()) lines.add(Component.literal("Durability: " + (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage()));
        });
    }
}
