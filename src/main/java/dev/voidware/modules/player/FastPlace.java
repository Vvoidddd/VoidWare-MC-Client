package dev.voidware.modules.player;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.mixin.gameplay.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BlockItem;

public final class FastPlace extends Module {
    public FastPlace() { super("fast_place", "FastPlace", "Remove the local block-placement delay while Use is held.", Category.PLAYER, true); }
    @Override public void tick() {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player != null && mc.screen == null && mc.options.keyUse.isDown() && player.getMainHandItem().getItem() instanceof BlockItem)
            ((MinecraftAccessor) mc).voidware$setRightClickDelay(0);
    }
}
