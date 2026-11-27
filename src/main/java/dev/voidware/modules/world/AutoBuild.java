package dev.voidware.modules.world;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.IntegerSetting;
import dev.voidware.world.LocalWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import org.jspecify.annotations.Nullable;

public final class AutoBuild extends Module {
    private final IntegerSetting radius = setting(new IntegerSetting("radius", "Platform radius", 2, 1, 8));
    private @Nullable BlockPos origin;
    private int index;
    public AutoBuild() {
        super("auto_build", "AutoBuild", "Creative platform builder: hold use with a block; fills air, one block per tick.", Category.WORLD, true);
    }
    @Override public void tick() {
        var mc = Minecraft.getInstance();
        var clientPlayer = mc.player;
        if (dev.voidware.VoidWareClient.active("freecam")) return;
        if (clientPlayer == null || mc.screen != null || !mc.options.keyUse.isDown()) { origin = null; index = 0; return; }
        var start = origin;
        if (start == null) { start = clientPlayer.blockPosition().below(); origin = start; }
        int r = radius.get();
        int width = 2 * r + 1;
        if (index >= width * width) return;
        var pos = start.offset(index % width - r, 0, index / width - r);
        index++;
        LocalWorld.execute(mc, player -> {
            if (!active() || !player.isCreative() || player.blockPosition().distSqr(pos) > 256) return;
            if (player.getMainHandItem().getItem() instanceof BlockItem item && player.level().getBlockState(pos).isAir()) {
                player.level().setBlockAndUpdate(pos, item.getBlock().defaultBlockState());
            }
        });
    }
    @Override protected void onDisable() { origin = null; index = 0; }
}
