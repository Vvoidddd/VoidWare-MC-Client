package dev.voidware.modules.world;

import dev.voidware.core.Category;
import dev.voidware.core.Module;
import dev.voidware.modules.player.PhysicalKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.HitResult;

public final class AutoMine extends Module {
    private boolean held;
    public AutoMine() { super("auto_mine", "AutoMine", "Hold Attack while pointing at a block; pause for screens and freecam.", Category.WORLD, true); }
    @Override public void tick() {
        var mc = Minecraft.getInstance();
        boolean mine = mc.player != null && mc.screen == null && mc.isWindowActive() && mc.hitResult != null
                && mc.hitResult.getType() == HitResult.Type.BLOCK && dev.voidware.modules.movement.Freecam.camera() == null;
        if (mine) { mc.options.keyAttack.setDown(true); held = true; }
        else release();
    }
    private void release() {
        if (held) { var key = Minecraft.getInstance().options.keyAttack; key.setDown(PhysicalKeys.down(key)); held = false; }
    }
    @Override protected void onDisable() { release(); }
}
