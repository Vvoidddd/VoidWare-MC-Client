package dev.voidware.modules.world;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.setting.IntegerSetting;
import dev.voidware.world.LocalWorld;
import java.util.ArrayDeque;
import java.util.HashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;

public final class VeinMiner extends Module {
    private final IntegerSetting limit = setting(new IntegerSetting("limit", "Maximum vein", 16, 1, 64));
    private boolean held;
    public VeinMiner() {
        super("vein_miner", "VeinMiner", "Press attack to mine connected ore or logs with your held tool (up to 64 blocks).", Category.WORLD, true);
    }
    @Override public void tick() {
        var mc = Minecraft.getInstance();
        if (dev.voidware.VoidWareClient.active("freecam")) return;
        boolean down = mc.screen == null && mc.options.keyAttack.isDown();
        boolean start = down && !held;
        held = down;
        if (!start || !(mc.hitResult instanceof BlockHitResult hit)
                || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return;
        var origin = hit.getBlockPos().immutable();
        int maximum = limit.get();
        LocalWorld.execute(mc, player -> {
            if (!active() || player.blockPosition().distSqr(origin) > 64) return;
            var level = player.level();
            var block = level.getBlockState(origin).getBlock();
            var key = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath();
            if (!key.endsWith("_ore") && !key.endsWith("_log") && !key.equals("ancient_debris")) return;
            var pending = new ArrayDeque<BlockPos>();
            var visited = new HashSet<BlockPos>();
            pending.add(origin);
            int mined = 0;
            while (!pending.isEmpty() && mined < maximum && visited.size() < 384) {
                var pos = pending.removeFirst();
                if (!visited.add(pos) || pos.distSqr(origin) > 144
                        || level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) continue;
                var state = level.getBlockState(pos);
                if (!state.is(block) || !player.hasCorrectToolForDrops(state)) continue;
                if (!player.gameMode.destroyBlock(pos)) continue;
                mined++;
                for (var direction : Direction.values()) pending.add(pos.relative(direction));
            }
        });
    }
    @Override protected void onDisable() { held = false; }
}
