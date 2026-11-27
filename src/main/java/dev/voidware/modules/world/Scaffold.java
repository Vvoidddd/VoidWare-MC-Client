package dev.voidware.modules.world;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.world.LocalWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;

public final class Scaffold extends Module {
    public Scaffold() {
        super("scaffold", "Scaffold", "Creative only: place your held block below your feet while holding use.", Category.WORLD, true);
    }
    @Override public void tick() {
        var mc = Minecraft.getInstance();
        if (dev.voidware.VoidWareClient.active("freecam")) return;
        if (mc.screen != null || !mc.options.keyUse.isDown()) return;
        LocalWorld.execute(mc, player -> {
            if (!active() || !player.isCreative()) return;
            var stack = player.getItemInHand(InteractionHand.MAIN_HAND);
            if (!(stack.getItem() instanceof BlockItem item)) return;
            var pos = player.blockPosition().below();
            if (player.level().getBlockState(pos).isAir()) player.level().setBlockAndUpdate(pos, item.getBlock().defaultBlockState());
        });
    }
}
